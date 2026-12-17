package com.ggg.mall.ware.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ggg.common.dto.SkuHasStockDto;
import com.ggg.common.utils.PageUtils;
import com.ggg.mall.ware.entity.WareSkuEntity;
import com.ggg.mall.ware.vo.LockStockResult;
import com.ggg.mall.ware.vo.WareSkuLockVO;

import java.util.List;
import java.util.Map;

/**
 * 商品库存
 *
 * @author dpb
 * @email dengpbs@163.com
 * @date 2021-11-24 19:46:02
 */
public interface WareSkuService extends IService<WareSkuEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void addStock(Long skuId, Long wareId, Integer skuNum);

    List<SkuHasStockDto> getSkusHasStock(List<Long> skuIds);

    Boolean orderLockStock(WareSkuLockVO vo);

    void unlockOrderStock(String orderSn);

    void deductOrderStock(String orderSn);
}

