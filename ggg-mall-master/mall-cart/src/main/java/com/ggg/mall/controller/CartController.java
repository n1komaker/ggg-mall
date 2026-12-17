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

}
