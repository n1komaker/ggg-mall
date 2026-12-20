package com.ggg.mall.service;

import com.ggg.mall.vo.Cart;
import com.ggg.mall.vo.CartItem;

import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * 购物车的Service接口
 */
public interface ICartService {

    public Cart getCartList();

    CartItem addCart(Long skuId, Integer num) throws ExecutionException, InterruptedException, Exception;

    CartItem getCartItem(Long skuId);

    List<CartItem> getUserCartItems();

    void checkItem(Long skuId, Integer check);

    void changeItemCount(Long skuId, Integer num);

    void deleteItem(Long skuId);

    void clearCheckedItems(Long memberId);

    /** 按商品精确移除购物车项（支付成功后只清理本订单内的商品） */
    void removeItemsBySku(Long memberId, java.util.List<Long> skuIds);
}
