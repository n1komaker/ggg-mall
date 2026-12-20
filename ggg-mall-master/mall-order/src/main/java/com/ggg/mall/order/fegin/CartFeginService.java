package com.ggg.mall.order.fegin;

import com.ggg.common.utils.R;
import com.ggg.mall.order.vo.OrderItemVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient("mall-cart")
public interface CartFeginService {

    @GetMapping("/getUserCartItems")
    List<OrderItemVo> getUserCartItems();

    @PostMapping("/clearCheckedItems")
    R clearCheckedItems(@RequestParam(value = "memberId", required = false) Long memberId);

    @PostMapping("/uncheckAllItems")
    R uncheckAllItems();

    @PostMapping("/deleteItemsApi")
    R deleteItemsApi(@RequestParam("skuIds") String skuIds, @RequestParam(value = "memberId", required = false) Long memberId);

    @PostMapping("/addCartApi")
    R addCartApi(@RequestParam("skuId") Long skuId, @RequestParam("num") Integer num);
}
