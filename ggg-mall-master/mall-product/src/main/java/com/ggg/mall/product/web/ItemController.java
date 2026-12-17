package com.ggg.mall.product.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ggg.mall.product.entity.SkuInfoEntity;
import com.ggg.mall.product.entity.SkuSaleAttrValueEntity;
import com.ggg.mall.product.service.SkuInfoService;
import com.ggg.mall.product.service.SkuSaleAttrValueService;
import com.ggg.mall.product.vo.SpuItemVO;
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * 商品详情的控制器
 */
@Controller
public class ItemController {

    @Autowired
    SkuInfoService skuInfoService;

    @Autowired
    SkuSaleAttrValueService skuSaleAttrValueService;

    /**
     * 根据前端传递的SkuId我们需要查询出对有的商品信息
     * @param skuId
     * @return
     */
    @Trace
    @GetMapping("/{skuId}.html")
    public String item(@PathVariable Long skuId, Model model) throws ExecutionException, InterruptedException {
        SpuItemVO itemVO = skuInfoService.item(skuId);
        model.addAttribute("item",itemVO);
        return "item";
    }

    /**
     * 点击销售属性（颜色/版本）切换到同 SPU 下对应的 SKU
     */
    @GetMapping("/sku/switch")
    public String switchSku(@RequestParam("spuId") Long spuId,
                            @RequestParam("attrValue") String attrValue,
                            @RequestParam(value = "currentSkuId", required = false) Long currentSkuId) {
        List<SkuInfoEntity> skus = skuInfoService.list(new QueryWrapper<SkuInfoEntity>().eq("spu_id", spuId));
        if (skus != null && !skus.isEmpty()) {
            List<Long> skuIds = skus.stream().map(SkuInfoEntity::getSkuId).collect(Collectors.toList());
            List<SkuSaleAttrValueEntity> matched = skuSaleAttrValueService.list(
                    new QueryWrapper<SkuSaleAttrValueEntity>()
                            .in("sku_id", skuIds)
                            .eq("attr_value", attrValue.trim()));
            if (matched != null && !matched.isEmpty()) {
                Long targetSkuId = matched.get(0).getSkuId();
                return "redirect:http://item.ggg.com/" + targetSkuId + ".html";
            }
        }
        Long fallback = currentSkuId != null ? currentSkuId : 101L;
        return "redirect:http://item.ggg.com/" + fallback + ".html";
    }
}
