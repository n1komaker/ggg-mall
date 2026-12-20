package com.ggg.mall.controller;

import com.ggg.common.constant.AuthConstant;
import com.ggg.common.vo.MemberVO;
import com.ggg.mall.Interceptor.AuthInterceptor;
import com.ggg.mall.service.ICartService;
import com.ggg.mall.vo.Cart;
import com.ggg.mall.vo.CartItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Controller
public class CartController {

    @Autowired
    private ICartService cartService;

    @GetMapping(value = "/getUserCartItems" )
    @ResponseBody
    public List<CartItem> getUserCartItems(){
        return cartService.getUserCartItems();
    }

    @GetMapping({"/cart_list", "/cart.html", "/cartList.html"})
    public String queryCartList(Model model){
        Cart cart = cartService.getCartList();
        model.addAttribute("cart",cart);
        return "cartList";
    }

    /**
     * 加入购物车
     * @return
     */
    @GetMapping("/addCart")
    public String addCart(@RequestParam("skuId") Long skuId
                            , @RequestParam("num") Integer num
                            , Model model){
        CartItem item = null;
        try {
            item = cartService.addCart(skuId,num);
        } catch (Exception e) {
            e.printStackTrace();
        }
        model.addAttribute("item",item);
        return "success";
    }

    @org.springframework.web.bind.annotation.RequestMapping("/checkCart")
    @ResponseBody
    public com.ggg.common.utils.R checkCart(@RequestParam("skuId") Long skuId,
                                            @RequestParam("isChecked") Integer isChecked) {
        cartService.checkItem(skuId, isChecked);
        return com.ggg.common.utils.R.ok();
    }

    @org.springframework.web.bind.annotation.RequestMapping("/countItem")
    @ResponseBody
    public com.ggg.common.utils.R countItem(@RequestParam("skuId") Long skuId,
                                            @RequestParam("num") Integer num) {
        cartService.changeItemCount(skuId, num);
        return com.ggg.common.utils.R.ok();
    }

    @org.springframework.web.bind.annotation.RequestMapping("/deleteItem")
    @ResponseBody
    public com.ggg.common.utils.R deleteItem(@RequestParam("skuId") Long skuId) {
        cartService.deleteItem(skuId);
        return com.ggg.common.utils.R.ok();
    }

    @org.springframework.web.bind.annotation.RequestMapping("/clearCheckedItems")
    @ResponseBody
    public com.ggg.common.utils.R clearCheckedItems(@RequestParam(value = "memberId", required = false) Long memberId) {
        cartService.clearCheckedItems(memberId);
        return com.ggg.common.utils.R.ok();
    }

    /**
     * 支付成功后精准清理：只移除本订单包含的商品，不误删用户勾选的其他商品
     */
    @org.springframework.web.bind.annotation.PostMapping("/deleteItemsApi")
    @ResponseBody
    public com.ggg.common.utils.R deleteItemsApi(@RequestParam("skuIds") String skuIds,
                                                 @RequestParam(value = "memberId", required = false) Long memberId) {
        java.util.List<Long> ids = new java.util.ArrayList<>();
        if (skuIds != null && !skuIds.trim().isEmpty()) {
            for (String s : skuIds.split(",")) {
                try {
                    ids.add(Long.parseLong(s.trim()));
                } catch (NumberFormatException ignore) {
                }
            }
        }
        cartService.removeItemsBySku(memberId, ids);
        return com.ggg.common.utils.R.ok();
    }

    /**
     * 取消勾选当前购物车全部商品（用于「再次购买」精准原样拉起订单，不清空用户原有购物车商品）
     */
    @org.springframework.web.bind.annotation.PostMapping("/uncheckAllItems")
    @ResponseBody
    public com.ggg.common.utils.R uncheckAllItems() {
        Cart cart = cartService.getCartList();
        if (cart != null && cart.getItems() != null) {
            for (CartItem ci : cart.getItems()) {
                if (ci.getSkuId() != null && ci.isCheck()) {
                    cartService.checkItem(ci.getSkuId(), 0);
                }
            }
        }
        return com.ggg.common.utils.R.ok();
    }

    /**
     * 供「再次购买」Feign 调用：将原订单商品按原数量加入并勾选，准备直接进入结算页
     */
    @org.springframework.web.bind.annotation.PostMapping("/addCartApi")
    @ResponseBody
    public com.ggg.common.utils.R addCartApi(@RequestParam("skuId") Long skuId,
                                             @RequestParam("num") Integer num) {
        int qty = (num != null && num > 0) ? num : 1;
        try {
            cartService.addCart(skuId, qty);
            cartService.changeItemCount(skuId, qty);
            cartService.checkItem(skuId, 1);
            return com.ggg.common.utils.R.ok();
        } catch (Exception e) {
            return com.ggg.common.utils.R.error(500, "加购失败: " + e.getMessage());
        }
    }

}
