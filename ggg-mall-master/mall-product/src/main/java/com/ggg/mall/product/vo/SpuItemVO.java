package com.ggg.mall.product.vo;

import com.ggg.mall.product.entity.SkuImagesEntity;
import com.ggg.mall.product.entity.SkuInfoEntity;
import com.ggg.mall.product.entity.SpuCommentEntity;
import com.ggg.mall.product.entity.SpuInfoDescEntity;
import com.ggg.mall.product.entity.SpuInfoEntity;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 商品详情页的数据对象
 */
@Data
public class SpuItemVO {
    // 1.sku的基本信息 pms_sku_info
    SkuInfoEntity info;

    boolean hasStock = true; // 是否有库存
    // 2.sku的图片信息pms_sku_images
    List<SkuImagesEntity> images;
    // 3.获取spu中的销售属性的组合
    List<SkuItemSaleAttrVo> saleAttrs;
    // 3.1 当前 SKU 实际拥有的销售属性值集合（用于精准高亮选定框）
    Set<String> currentAttrValues;
    // 4.获取SPU的介绍
    SpuInfoDescEntity desc;

    // 5.获取SPU的规格参数
    List<SpuItemGroupAttrVo> baseAttrs;

    // 6.绑定的对应的秒杀服务
    SeckillVO seckillVO;

    // 7.火热预约（真实热销SKU）
    List<SkuInfoEntity> hotSkus;

    // 8.看了又看（同分类真实推荐SKU）
    List<SkuInfoEntity> relatedSkus;

    // 9.商品评价列表（来自 pms_spu_comment）
    List<SpuCommentEntity> comments;

    // 10.好评率（百分比整数，如 98）
    int goodRate = 98;

    // 11.真实品牌名与分类名（用于动态面包屑与店铺名）
    String brandName;
    String catalogName;

}
