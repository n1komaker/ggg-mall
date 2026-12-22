package com.ggg.mall.mallsearch.service.impl;

import com.alibaba.fastjson.JSON;
import com.ggg.common.dto.es.SkuESModel;
import com.ggg.mall.mallsearch.config.MallElasticSearchConfiguration;
import com.ggg.mall.mallsearch.constant.ESConstant;
import com.ggg.mall.mallsearch.service.MallSearchService;
import com.ggg.mall.mallsearch.vo.SearchParam;
import com.ggg.mall.mallsearch.vo.SearchResult;
import org.apache.lucene.search.TotalHits;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.recycler.Recycler;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.NestedQueryBuilder;
import org.elasticsearch.index.query.Operator;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.ParsedNested;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedLongTerms;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MallSearchServiceImpl implements MallSearchService {

    @Autowired
    private RestHighLevelClient client;

    @Override
    public SearchResult search(SearchParam param) {
        SearchResult result = null;
        // 1. 准备检索的请求
        SearchRequest request = buildSearchRequest(param);

        try {
            // 2.执行检索操作
            SearchResponse response = client.search(request, MallElasticSearchConfiguration.COMMON_OPTIONS);
            // 3.需要把检索的信息封装为SearchResult
            result = buildSearchResult(response,param);
        } catch (Exception e) {

        }
        return result;
    }

    /**
     * 构建检索的请求
     * 模糊匹配，关键字匹配
     * 过滤(类别，品牌，属性，价格区间，库存)
     * 排序
     * 分页
     * 高亮
     * 聚合分析
     * @param param
     * @return
     */
    private SearchRequest buildSearchRequest(SearchParam param) {
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(ESConstant.PRODUCT_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        // 构建具体的检索的条件
        // 1.构建bool查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 1.1 关键字的条件（支持一级品类 "A / B / C" 按斜杠拆分 OR 匹配，忽略"全部商品分类"等全量占位词，普通多词搜索按 AND 精准匹配）
        if(!StringUtils.isEmpty(param.getKeyword())){
            String kw = param.getKeyword().trim();
            boolean isAllPlaceholder = "全部".equals(kw) || "全部商品".equals(kw) || "全部分类".equals(kw)
                    || "全部商品分类".equals(kw) || "全部结果".equals(kw) || "综合排序".equals(kw);
            if (!isAllPlaceholder) {
                if (kw.contains("/")) {
                    BoolQueryBuilder slashOrQuery = QueryBuilders.boolQuery();
                    for (String part : kw.split("/")) {
                        String p = part.trim();
                        if (!p.isEmpty()) {
                            slashOrQuery.should(QueryBuilders.multiMatchQuery(p, "subTitle", "brandName", "catalogName")
                                    .type(MultiMatchQueryBuilder.Type.CROSS_FIELDS)
                                    .operator(Operator.AND));
                        }
                    }
                    slashOrQuery.minimumShouldMatch(1);
                    boolQuery.must(slashOrQuery);
                } else {
                    boolQuery.must(QueryBuilders.multiMatchQuery(kw, "subTitle", "brandName", "catalogName")
                            .type(MultiMatchQueryBuilder.Type.CROSS_FIELDS)
                            .operator(Operator.AND));
                }
            }
        }
        // 1.2 类别的检索条件（支持多选 OR 过滤）
        if(param.getCatalog3Id() != null && !param.getCatalog3Id().isEmpty()){
            boolQuery.filter(QueryBuilders.termsQuery("catalogId", param.getCatalog3Id()));
        }
        // 1.3 品牌的检索条件
        if(param.getBrandId() != null && param.getBrandId().size() > 0){
            boolQuery.filter(QueryBuilders.termsQuery("brandId",param.getBrandId()));
        }
        // 1.4 是否有库存
        if(param.getHasStock() != null){
            boolQuery.filter(QueryBuilders.termQuery("hasStock",param.getHasStock() == 1));
        }
        // 1.5 根据价格区间来检索
        if(!StringUtils.isEmpty(param.getSkuPrice())){
            String[] msg = param.getSkuPrice().split("_");
            RangeQueryBuilder skuPrice = QueryBuilders.rangeQuery("skuPrice");
            if(msg.length == 2){
                // 说明是 200_300
                skuPrice.gte(msg[0]);
                skuPrice.lte(msg[1]);
            }else if(msg.length == 1){
                // 说明是 _300  200_
                if(param.getSkuPrice().endsWith("_")){
                    // 说明是 200_
                    skuPrice.gte(msg[0]);
                }
                if(param.getSkuPrice().startsWith("_")){
                    // 说明是 _300
                    skuPrice.lte(msg[0]);
                }
            }
            boolQuery.filter(skuPrice);
        }
        // 1.6 属性的检索条件：按 attrId 分组，同属性多选为 OR，跨属性为 AND（兼容 attrs=1_A&attrs=1_B 与 attrs=1_A:B）
        if(param.getAttrs() != null && !param.getAttrs().isEmpty()){
            Map<String, Set<String>> groupedAttrs = new LinkedHashMap<>();
            for (String attrStr : param.getAttrs()) {
                if (StringUtils.isEmpty(attrStr)) continue;
                int sepIdx = attrStr.indexOf('_');
                if (sepIdx <= 0 || sepIdx >= attrStr.length() - 1) continue;
                String attrId = attrStr.substring(0, sepIdx).trim();
                String rawVals = attrStr.substring(sepIdx + 1);
                Set<String> valSet = groupedAttrs.computeIfAbsent(attrId, k -> new LinkedHashSet<>());
                for (String v : rawVals.split(":")) {
                    String tv = v.trim();
                    if (!tv.isEmpty()) valSet.add(tv);
                }
            }
            for (Map.Entry<String, Set<String>> entry : groupedAttrs.entrySet()) {
                if (entry.getValue().isEmpty()) continue;
                BoolQueryBuilder boolNestedQuery = QueryBuilders.boolQuery();
                boolNestedQuery.must(QueryBuilders.termQuery("attrs.attrId", entry.getKey()));
                boolNestedQuery.must(QueryBuilders.termsQuery("attrs.attrValue", entry.getValue()));
                NestedQueryBuilder nestedQuery = QueryBuilders.nestedQuery("attrs", boolNestedQuery, ScoreMode.None);
                boolQuery.filter(nestedQuery);
            }
        }
        sourceBuilder.query(boolQuery);

        // 2.排序
        if(!StringUtils.isEmpty(param.getSort())){
            // sort=salaCount_asc/desc
            String[] s = param.getSort().split("_");
            SortOrder order = s[1].equalsIgnoreCase("asc")?SortOrder.ASC:SortOrder.DESC;
            sourceBuilder.sort(s[0], order);
        }
        // 3.处理分页
        // Integer pageNum; // 页码
        if(param.getPageNum() != null){
            // 需要做分页处理 pageSize = 5
            // pageNum:1 from:0  [0,1,2,3,4]
            // pageNum:2 from:5 [5,6,7,8,9]
            // from = ( pageNum - 1 ) * pageSize
            sourceBuilder.from( (param.getPageNum() - 1 ) * ESConstant.PRODUCT_PAGESIZE);
            sourceBuilder.size(ESConstant.PRODUCT_PAGESIZE);
        }

        // 4. 设置高亮
        if(!StringUtils.isEmpty(param.getKeyword())){
            // 如果有根据关键字查询那么我们才需要高亮设置
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("subTitle");
            highlightBuilder.preTags("<b style='color:red'>");
            highlightBuilder.postTags("</b>");
            sourceBuilder.highlighter(highlightBuilder);
        }

        // 5.聚合运算
        // 5.1 品牌的聚合
        TermsAggregationBuilder brand_agg = AggregationBuilders.terms("brand_agg");
        brand_agg.field("brandId");
        brand_agg.size(50);
        // 品牌的子聚合
        brand_agg.subAggregation(AggregationBuilders.terms("brand_name_agg").field("brandName").size(10));
        brand_agg.subAggregation(AggregationBuilders.terms("brand_img_agg").field("brandImg").size(10));
        sourceBuilder.aggregation(brand_agg);

        // 5.2 类别的聚合
        TermsAggregationBuilder catalog_agg = AggregationBuilders.terms("catalog_agg");
        catalog_agg.field("catalogId");
        catalog_agg.size(10);
        // 类别的子聚合
        catalog_agg.subAggregation(AggregationBuilders.terms("catalog_name_agg").field("catalogName").size(10));
        sourceBuilder.aggregation(catalog_agg);

        // 5.3 属性的聚合
        NestedAggregationBuilder attr_agg = AggregationBuilders.nested("attr_agg", "attrs");
        // 属性id聚合
        TermsAggregationBuilder attr_id_agg = AggregationBuilders.terms("attr_id_agg");
        attr_id_agg.field("attrs.attrId");
        attr_id_agg.size(10);
        // 属性id下的子聚合 属性名称和属性值
        attr_id_agg.subAggregation(AggregationBuilders.terms("attr_name_agg").field("attrs.attrName").size(10));
        attr_id_agg.subAggregation(AggregationBuilders.terms("attr_value_agg").field("attrs.attrValue").size(10));
        attr_agg.subAggregation(attr_id_agg);
        sourceBuilder.aggregation(attr_agg);

        System.out.println("--->"+sourceBuilder.toString());
        searchRequest.source(sourceBuilder);

        return searchRequest;
    }

    /**
     * 根据检索的结果解析封装为SearchResult对象
     * @param response
     * @return
     */
    private SearchResult buildSearchResult(SearchResponse response,SearchParam param){
        SearchResult result = new SearchResult();
        SearchHits hits = response.getHits();
        // 1.检索的所有商品信息
        SearchHit[] products = hits.getHits();
        List<SkuESModel> esModels = new ArrayList<>();
        if(products != null && products.length > 0){
            for (SearchHit product : products) {
                String sourceAsString = product.getSourceAsString();
                // 把json格式的字符串通过fastjson转换为SkuESModel对象
                SkuESModel model = JSON.parseObject(sourceAsString, SkuESModel.class);
                if(!StringUtils.isEmpty(param.getKeyword())){
                    // 我们需要设置高亮（若命中品牌名或分类名时 subTitle 可能无高亮片段，需判空）
                    HighlightField subTitle = product.getHighlightFields().get("subTitle");
                    if(subTitle != null && subTitle.getFragments() != null && subTitle.getFragments().length > 0){
                        String subTitleHighlight = subTitle.getFragments()[0].string();
                        model.setSubTitle(subTitleHighlight); // 设置高亮
                    }
                }
                esModels.add(model);
            }
        }
        result.setProducts(esModels);
        Aggregations aggregations = response.getAggregations();
        // 2.当前商品所涉及到的所有的品牌
        ParsedLongTerms brand_agg = aggregations.get("brand_agg");
        List<? extends Terms.Bucket> buckets = brand_agg.getBuckets();
        // 存储所有品牌的容器
        List<SearchResult.BrandVO> brandVOS = new ArrayList<>();
        if(buckets!=null && buckets.size() > 0){
            for (Terms.Bucket bucket : buckets) {
                SearchResult.BrandVO brandVO = new SearchResult.BrandVO();
                // 获取品牌的key
                String keyAsString = bucket.getKeyAsString();
                brandVO.setBrandId(Long.parseLong(keyAsString)); // 设置品牌的编号
                // 然后我们需要获取品牌的名称和图片的地址
                ParsedStringTerms brand_img_agg = bucket.getAggregations().get("brand_img_agg");
                List<? extends Terms.Bucket> bucketsImg = brand_img_agg.getBuckets();
                if(bucketsImg != null && bucketsImg.size() > 0){
                    String img = bucketsImg.get(0).getKeyAsString();
                    brandVO.setBrandImg(img);
                }
                // 获取品牌名称的信息
                ParsedStringTerms brand_name_agg = bucket.getAggregations().get("brand_name_agg");
                String breadName = brand_name_agg.getBuckets().get(0).getKeyAsString();
                brandVO.setBrandName(breadName);

                brandVOS.add(brandVO);
            }
        }
        result.setBrands(brandVOS);
        // 3.当前商品涉及到的所有的类别信息
        ParsedLongTerms catalog_agg = aggregations.get("catalog_agg");
        List<? extends Terms.Bucket> bucketsCatalogs = catalog_agg.getBuckets();
        // 创建一个保存所有类别的容器
        List<SearchResult.CatalogVO> catalogVOS = new ArrayList<>();
        if(bucketsCatalogs != null && bucketsCatalogs.size() > 0){
            for (Terms.Bucket bucket : bucketsCatalogs) {
                SearchResult.CatalogVO catalogVO = new SearchResult.CatalogVO();
                String keyAsString = bucket.getKeyAsString(); // 获取类别的编号
                catalogVO.setCatalogId(Long.parseLong(keyAsString));
                // 获取类别的名称
                ParsedStringTerms catalog_name_agg = bucket.getAggregations().get("catalog_name_agg");
                String catalogName = catalog_name_agg.getBuckets().get(0).getKeyAsString();
                catalogVO.setCatalogName(catalogName);
                catalogVOS.add(catalogVO);
            }
        }
        result.setCatalogs(catalogVOS);
        // 4.当前商品涉及到的所有的属性信息
        ParsedNested attr_agg = aggregations.get("attr_agg");
        ParsedLongTerms attr_id_agg = attr_agg.getAggregations().get("attr_id_agg");
        List<? extends Terms.Bucket> bucketsAttr = attr_id_agg.getBuckets();
        List<SearchResult.AttrVo > attrVos = new ArrayList<>();
        if(bucketsAttr != null && bucketsAttr.size() > 0){
            for (Terms.Bucket bucket : bucketsAttr) {
                SearchResult.AttrVo attrVo = new SearchResult.AttrVo();
                // 获取属性的编号
                String keyAsString = bucket.getKeyAsString();
                attrVo.setAttrId(Long.parseLong(keyAsString));
                // 又得分别获取 属性的名称 和 属性的值
                ParsedStringTerms attr_name_agg = bucket.getAggregations().get("attr_name_agg");
                String attrName = attr_name_agg.getBuckets().get(0).getKeyAsString(); // 属性的名称
                attrVo.setAttrName(attrName);
                ParsedStringTerms attr_value_agg = bucket.getAggregations().get("attr_value_agg");
                if(attr_value_agg.getBuckets() != null && attr_value_agg.getBuckets().size() > 0 ){
                    List<String> values = attr_value_agg.getBuckets().stream().map(item -> {
                        String keyAsString1 = item.getKeyAsString();
                        return keyAsString1;
                    }).collect(Collectors.toList());
                    attrVo.setAttrValue(values);
                }
                attrVos.add(attrVo);
            }

        }
        result.setAttrs(attrVos);
        // 5. 分页信息  当前页 总的记录数  总页数
        long total = hits.getTotalHits().value;
        result.setTotal(total);// 设置总记录数  6 /5  1+1
        int curPage = param.getPageNum() == null || param.getPageNum() < 1 ? 1 : param.getPageNum();
        result.setPageNum(curPage); // 设置当前页
        long totalPage = total == 0 ? 1 : (total % ESConstant.PRODUCT_PAGESIZE == 0 ? total / ESConstant.PRODUCT_PAGESIZE : (total / ESConstant.PRODUCT_PAGESIZE + 1));
        result.setTotalPages((int)totalPage); // 设置总的页数
        // 仅返回当前页的前2页与后2页页码，其余由前端以省略号折叠
        List<Integer> navs = new ArrayList<>();
        int startPage = Math.max(1, curPage - 2);
        int endPage = Math.min((int) totalPage, curPage + 2);
        for (int i = startPage; i <= endPage; i++) {
            navs.add(i);
        }
        result.setNavs(navs);
        return result;
    }
}
