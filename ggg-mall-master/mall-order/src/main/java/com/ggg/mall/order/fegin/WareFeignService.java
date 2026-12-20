package com.ggg.mall.order.fegin;

import com.ggg.common.utils.R;
import com.ggg.mall.order.vo.LockStockResult;
import com.ggg.mall.order.vo.WareSkuLockVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient("mall-ware")
public interface WareFeignService {

    @PostMapping("/ware/waresku/lock/order")
    R orderLockStock(@RequestBody WareSkuLockVO vo);

    @PostMapping("/ware/waresku/unlock/order")
    R unlockOrderStock(@RequestParam("orderSn") String orderSn);

    @PostMapping("/ware/waresku/deduct/order")
    R deductOrderStock(@RequestParam("orderSn") String orderSn);

    @PostMapping("/ware/waresku/hasStock")
    java.util.List<com.ggg.common.dto.SkuHasStockDto> getSkusHasStock(@RequestBody java.util.List<Long> skuIds);
}
