package com.ggg.mall.product.service.impl;

import com.alibaba.fastjson.JSON;
import com.ggg.common.utils.R;
import com.ggg.mall.product.entity.SkuImagesEntity;
import com.ggg.mall.product.entity.SkuSaleAttrValueEntity;
import com.ggg.mall.product.entity.SpuCommentEntity;
import com.ggg.mall.product.entity.SpuInfoDescEntity;
import com.ggg.mall.product.fegin.SeckillFeignService;
import com.ggg.mall.product.service.*;
import com.ggg.mall.product.vo.SeckillVO;
import com.ggg.mall.product.vo.SkuItemSaleAttrVo;
import com.ggg.mall.product.vo.SpuItemGroupAttrVo;
import com.ggg.mall.product.vo.SpuItemVO;
import org.apache.skywalking.apm.toolkit.trace.Tag;
import org.apache.skywalking.apm.toolkit.trace.Tags;
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ggg.common.utils.PageUtils;
import com.ggg.common.utils.Query;

import com.ggg.mall.product.dao.SkuInfoDao;
import com.ggg.mall.product.entity.SkuInfoEntity;
import org.springframework.util.StringUtils;


@Service("skuInfoService")
public class SkuInfoServiceImpl extends ServiceImpl<SkuInfoDao, SkuInfoEntity> implements SkuInfoService {

    @Autowired
    SkuInfoDao skuInfoDao;

    @Autowired
    SkuImagesService skuImagesService;

    @Autowired
    SpuInfoDescService spuInfoDescService;

    @Autowired
    AttrGroupService attrGroupService;

    @Autowired
    SkuSaleAttrValueService skuSaleAttrValueService;

    @Autowired
    ThreadPoolExecutor threadPoolExecutor;

    @Autowired
    SeckillFeignService seckillFeignService;

    @Autowired
    SpuCommentService spuCommentService;

    @Autowired
    BrandService brandService;

    @Autowired
    CategoryService categoryService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SkuInfoEntity> page = this.page(
                new Query<SkuInfoEntity>().getPage(params),
                new QueryWrapper<SkuInfoEntity>()
        );

        return new PageUtils(page);
    }

    /**
     * SKU 信息检索的方法
     * 类别
     * 品牌
     * 价格区间
     * 检索的关键字
     * 分页查询
     *
     * @param params
     * @return
     */
    @Override
    public PageUtils queryPageByCondition(Map<String, Object> params) {
        QueryWrapper<SkuInfoEntity> wrapper = new QueryWrapper<>();
        // 检索关键字
        String key = (String) params.get("key");
        if(!StringUtils.isEmpty(key)){
            wrapper.and(w->{
               w.eq("sku_id",key).or().like("sku_name",key);
            });
        }

        // 分类
        String catalogId = (String)params.get("catalogId");
        if(!StringUtils.isEmpty(catalogId) && !"0".equalsIgnoreCase(catalogId)){
            wrapper.eq("catalog_id",catalogId);
        }
        // 品牌
        String brandId = (String)params.get("brandId");
        if(!StringUtils.isEmpty(brandId) && !"0".equalsIgnoreCase(brandId)){
            wrapper.eq("brand_id",brandId);
        }
        // 价格区间
        String min = (String) params.get("min");
        if(!StringUtils.isEmpty(min)){
            wrapper.ge("price",min);
        }
        String max = (String) params.get("max");
        if(!StringUtils.isEmpty(max)){
            try {
                // 如果max=0那么我们也不需要加这个条件
                BigDecimal bigDecimal = new BigDecimal(max);
                if(bigDecimal.compareTo(new BigDecimal(0)) == 1){
                    // 说明 max > 0
                    wrapper.le("price",max);
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        IPage<SkuInfoEntity> page = this.page(
                new Query<SkuInfoEntity>().getPage(params),
                wrapper
        );

        return new PageUtils(page);
    }

    /**
     * 根据spu查询所有的sku信息
     * @param spuId
     * @return
     */
    @Override
    public List<SkuInfoEntity> getSkusBySpuId(Long spuId) {
        List<SkuInfoEntity> list = this.list(new QueryWrapper<SkuInfoEntity>().eq("spu_id", spuId));
        return list;
    }

    @Trace
    @Tags({
            @Tag(key="item",value = "returnedObj")
            ,@Tag(key="itemParam",value = "arg[0]")
    })
    @Override
    public SpuItemVO item(Long skuId) throws ExecutionException, InterruptedException {
        SpuItemVO vo = new SpuItemVO();
        CompletableFuture<SkuInfoEntity> skuInfoFuture = CompletableFuture.supplyAsync(() -> {
            // 1.sku的基本信息 pms_sku_info
            SkuInfoEntity skuInfoEntity = getById(skuId);
            vo.setInfo(skuInfoEntity);

            return skuInfoEntity;
        }, threadPoolExecutor);

        CompletableFuture<Void> saleFuture = skuInfoFuture.thenAcceptAsync((res) -> {
            // 3.获取spu中的销售属性的组合
            List<SkuItemSaleAttrVo> saleAttrs = skuSaleAttrValueService
                    .getSkuSaleAttrValueBySpuId(res.getSpuId());
            vo.setSaleAttrs(saleAttrs);
        }, threadPoolExecutor);

        CompletableFuture<Void> spuFuture = skuInfoFuture.thenAcceptAsync((res) -> {
            // 4.获取SPU的介绍
            SpuInfoDescEntity spuInfoDescEntity = spuInfoDescService.getById(res.getSpuId());
            vo.setDesc(spuInfoDescEntity);
        }, threadPoolExecutor);


        CompletableFuture<Void> groupFuture = skuInfoFuture.thenAcceptAsync((res) -> {
            // 5.获取SPU的规格参数
            List<SpuItemGroupAttrVo> groupAttrVo = attrGroupService
                    .getAttrgroupWithSpuId(res.getSpuId(), res.getCatalogId());
            vo.setBaseAttrs(groupAttrVo);
        }, threadPoolExecutor);

        CompletableFuture<Void> imageFuture = CompletableFuture.runAsync(() -> {
            // 2.sku的图片信息pms_sku_images
            List<SkuImagesEntity> images = skuImagesService.getImagesBySkuId(skuId);
            vo.setImages(images);
        }, threadPoolExecutor);

        CompletableFuture<Void> seckillFuture = CompletableFuture.runAsync(() -> {
            // 查询商品的秒杀活动
            R r = seckillFeignService.getSeckillSessionBySkuId(skuId);
            if(r.getCode() == 0){
                SeckillVO seckillVO = JSON.parseObject(r.get("data").toString(),SeckillVO.class);
                vo.setSeckillVO(seckillVO);
            }
        }, threadPoolExecutor);

        CompletableFuture<Void> currentAttrFuture = CompletableFuture.runAsync(() -> {
            // 3.1 当前 SKU 的真实销售属性值集合（精准高亮选中框）
            List<SkuSaleAttrValueEntity> curAttrs = skuSaleAttrValueService.list(
                    new QueryWrapper<SkuSaleAttrValueEntity>().eq("sku_id", skuId));
            Set<String> valSet = curAttrs == null ? Collections.emptySet()
                    : curAttrs.stream()
                    .filter(a -> a.getAttrValue() != null)
                    .map(a -> a.getAttrValue().trim())
                    .collect(Collectors.toSet());
            vo.setCurrentAttrValues(valSet);
        }, threadPoolExecutor);

        CompletableFuture<Void> recommendFuture = skuInfoFuture.thenAcceptAsync((res) -> {
            // 7.火热预约（热销真实SKU）
            List<SkuInfoEntity> hotSkus = this.list(
                    new QueryWrapper<SkuInfoEntity>()
                            .ne("sku_id", skuId)
                            .orderByDesc("sale_count", "sku_id")
                            .last("LIMIT 4"));
            vo.setHotSkus(hotSkus);

            // 8.看了又看（同分类真实推荐SKU）
            List<SkuInfoEntity> relatedSkus = this.list(
                    new QueryWrapper<SkuInfoEntity>()
                            .eq("catalog_id", res.getCatalogId())
                            .ne("sku_id", skuId)
                            .orderByAsc("sku_id")
                            .last("LIMIT 4"));
            if (relatedSkus == null || relatedSkus.size() < 4) {
                relatedSkus = this.list(
                        new QueryWrapper<SkuInfoEntity>()
                                .ne("sku_id", skuId)
                                .orderByAsc("sku_id")
                                .last("LIMIT 4"));
            }
            vo.setRelatedSkus(relatedSkus);
        }, threadPoolExecutor);

        CompletableFuture<Void> commentFuture = skuInfoFuture.thenAcceptAsync((res) -> {
            // 9.商品评价（优先当前 SPU 真实评价；若该 SPU 评价不足则按 SPU 哈希补充真实的好评/中评/差评组合）
            List<SpuCommentEntity> comments = spuCommentService.list(
                    new QueryWrapper<SpuCommentEntity>()
                            .eq("spu_id", res.getSpuId())
                            .orderByDesc("create_time", "id")
                            .last("LIMIT 30"));
            if (comments == null || comments.size() < 4) {
                long offset = res.getSpuId() != null ? (res.getSpuId() % 40) : 0;
                List<SpuCommentEntity> merged = new java.util.ArrayList<>();
                if (comments != null) merged.addAll(comments);
                merged.addAll(spuCommentService.list(
                        new QueryWrapper<SpuCommentEntity>().ge("star", 4).orderByDesc("id").last("LIMIT " + offset + ", 5")));
                merged.addAll(spuCommentService.list(
                        new QueryWrapper<SpuCommentEntity>().eq("star", 3).orderByDesc("id").last("LIMIT " + (offset % 20) + ", 2")));
                merged.addAll(spuCommentService.list(
                        new QueryWrapper<SpuCommentEntity>().le("star", 2).orderByDesc("id").last("LIMIT " + (offset % 20) + ", 2")));
                comments = merged;
            }
            vo.setComments(comments);
            if (comments != null && !comments.isEmpty()) {
                long goodCnt = comments.stream().filter(c -> c.getStar() == null || c.getStar() >= 4).count();
                vo.setGoodRate((int) Math.round(goodCnt * 100.0 / comments.size()));
            }
        }, threadPoolExecutor);

        CompletableFuture<Void> metaFuture = skuInfoFuture.thenAcceptAsync((res) -> {
            if (res.getBrandId() != null) {
                com.ggg.mall.product.entity.BrandEntity brand = brandService.getById(res.getBrandId());
                if (brand != null) vo.setBrandName(brand.getName());
            }
            if (res.getCatalogId() != null) {
                com.ggg.mall.product.entity.CategoryEntity cat = categoryService.getById(res.getCatalogId());
                if (cat != null) vo.setCatalogName(cat.getName());
            }
        }, threadPoolExecutor);

        CompletableFuture.allOf(saleFuture, spuFuture, imageFuture, groupFuture, seckillFuture,
                currentAttrFuture, recommendFuture, commentFuture, metaFuture).get();
        return vo;
    }

    @Override
    public List<String> getSkuSaleAttrs(Long skuId) {

        return this.skuInfoDao.getSkuSaleAttrs(skuId);
    }

}