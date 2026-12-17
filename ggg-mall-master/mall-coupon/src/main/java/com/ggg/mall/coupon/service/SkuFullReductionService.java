package com.ggg.mall.coupon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ggg.common.dto.SkuReductionDTO;
import com.ggg.common.utils.PageUtils;
import com.ggg.mall.coupon.entity.SkuFullReductionEntity;

import java.util.Map;

/**
 * 商品满减信息
 *
 * @author dpb
 * @email dengpbs@163.com
 * @date 2021-11-24 19:50:53
 */
public interface SkuFullReductionService extends IService<SkuFullReductionEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void saveSkuReduction(SkuReductionDTO dto);
}

