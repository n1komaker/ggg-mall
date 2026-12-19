package com.ggg.mall.order.web;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.ggg.common.constant.OrderConstant;
import com.ggg.common.exception.NoStockExecption;
import com.ggg.mall.order.config.AlipayTemplate;
import com.ggg.mall.order.service.OrderService;
import com.ggg.mall.order.vo.OrderConfirmVo;
import com.ggg.mall.order.vo.OrderResponseVO;
import com.ggg.mall.order.vo.OrderSubmitVO;
import com.ggg.mall.order.vo.PayVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.jws.WebParam;
import javax.servlet.http.HttpServletRequest;

@Controller
public class OrderWebController {

    @Autowired
    private OrderService orderService;

    @Autowired
    AlipayTemplate alipayTemplate;

    @Autowired
    com.ggg.mall.order.fegin.MemberFeginService memberFeginService;

    @Autowired
    com.ggg.mall.order.fegin.CartFeginService cartFeginService;

    @GetMapping("/toTrade")
    public String toTrade(Model model){
        // TODO 查询订单确认页需要的信息
        OrderConfirmVo confirmVo = orderService.confirmOrder();
        model.addAttribute("confirmVo",confirmVo);
        return "confirm";
    }

    @PostMapping("/orderSubmit")
    public String orderSubmit(OrderSubmitVO vo, Model model, RedirectAttributes redirectAttributes){
        Integer code = 0;
        OrderResponseVO responseVO = null;
        try{
            responseVO = orderService.submitOrder(vo);
            code = responseVO.getCode();
        }catch (NoStockExecption e){
            code = 2;
        }

        if(code == 0){
            model.addAttribute("orderResponseVO",responseVO);
            // 表示下单操作成功
            return "pay";
        }else{
            String msg = "订单失败";
            if(code == 1){
                msg = msg + ":重复提交";
            }else if(code == 2){
                msg = msg + ":锁定库存失败";
            }else if(code == 3){
                msg = msg + ":购物车中未选择商品";
            }
            redirectAttributes.addFlashAttribute("msg",msg);
            // 表示下单操作失败
            return "redirect:http://order.ggg.com/toTrade";
        }
    }

    @GetMapping("/list.html")
    public String orderListPage(Model model) {
        model.addAttribute("orders", orderService.listCurrentMemberOrders());
        return "list";
    }

    @GetMapping("/detail.html")
    public String orderDetailPage(@RequestParam(value = "orderSn", required = false) String orderSn, Model model) {
        model.addAttribute("order", orderService.getOrderDetail(orderSn));
        return "detail";
    }

    @GetMapping("/payPage")
    public String payPage(@RequestParam("orderSn") String orderSn, Model model) {
        com.ggg.mall.order.entity.OrderEntity order = orderService.getOrderDetail(orderSn);
        if (order == null) {
            return "redirect:http://order.ggg.com/list.html";
        }
        OrderResponseVO responseVO = new OrderResponseVO();
        responseVO.setCode(0);
        responseVO.setOrderEntity(order);
        model.addAttribute("orderResponseVO", responseVO);
        return "pay";
    }

    @PostMapping("/order/cancel")
    @ResponseBody
    public com.ggg.common.utils.R cancelOrder(@RequestParam("orderSn") String orderSn) {
        boolean ok = orderService.cancelOrder(orderSn);
        return ok ? com.ggg.common.utils.R.ok("订单已取消，库存已释放")
                : com.ggg.common.utils.R.error(400, "仅待付款订单可取消");
    }

    @PostMapping("/order/confirmReceipt")
    @ResponseBody
    public com.ggg.common.utils.R confirmReceipt(@RequestParam("orderSn") String orderSn) {
        boolean ok = orderService.confirmReceipt(orderSn);
        return ok ? com.ggg.common.utils.R.ok("已确认收货，订单完成")
                : com.ggg.common.utils.R.error(400, "当前订单状态不可确认收货");
    }

    /**
     * 再次购买：按原订单商品与数量恢复至购物车并精准勾选，直接拉起结算确认页
     */
    @GetMapping("/order/buyAgain")
    public String buyAgain(@RequestParam("orderSn") String orderSn) {
        com.ggg.mall.order.entity.OrderEntity order = orderService.getOrderDetail(orderSn);
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return "redirect:http://order.ggg.com/list.html";
        }
        try {
            cartFeginService.uncheckAllItems();
            for (com.ggg.mall.order.entity.OrderItemEntity item : order.getOrderItems()) {
                if (item.getSkuId() != null) {
                    int qty = (item.getSkuQuantity() != null && item.getSkuQuantity() > 0) ? item.getSkuQuantity() : 1;
                    cartFeginService.addCartApi(item.getSkuId(), qty);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:http://cart.ggg.com/cart_list";
        }
        return "redirect:http://order.ggg.com/toTrade";
    }

    /**
     * 新增当前登录会员的真实收货地址（持久化至 mall-member ums_member_receive_address）
     */
    @PostMapping("/order/address/add")
    @ResponseBody
    public com.ggg.common.utils.R addAddress(@RequestParam("name") String name,
                                             @RequestParam("phone") String phone,
                                             @RequestParam(value = "province", defaultValue = "") String province,
                                             @RequestParam(value = "city", defaultValue = "") String city,
                                             @RequestParam(value = "region", defaultValue = "") String region,
                                             @RequestParam("detailAddress") String detailAddress) {
        com.ggg.common.vo.MemberVO member = (com.ggg.common.vo.MemberVO) com.ggg.mall.order.interceptor.AuthInterceptor.threadLocal.get();
        if (member == null) {
            return com.ggg.common.utils.R.error(401, "请先登录");
        }
        if (StringUtils.isBlank(name) || StringUtils.isBlank(phone) || StringUtils.isBlank(detailAddress)) {
            return com.ggg.common.utils.R.error(400, "收货人、手机号和详细地址不能为空");
        }
        com.ggg.mall.order.vo.MemberAddressVo vo = new com.ggg.mall.order.vo.MemberAddressVo();
        vo.setMemberId(member.getId());
        vo.setName(name.trim());
        vo.setPhone(phone.trim());
        vo.setProvince(province.trim());
        vo.setCity(city.trim());
        vo.setRegion(region.trim());
        vo.setDetailAddress(detailAddress.trim());
        vo.setDefaultStatus(0);
        return memberFeginService.saveAddress(vo);
    }

    /**
     * 删除收货地址
     */
    @PostMapping("/order/address/delete")
    @ResponseBody
    public com.ggg.common.utils.R deleteAddress(@RequestParam("id") Long id) {
        com.ggg.common.vo.MemberVO member = (com.ggg.common.vo.MemberVO) com.ggg.mall.order.interceptor.AuthInterceptor.threadLocal.get();
        if (member == null) {
            return com.ggg.common.utils.R.error(401, "请先登录");
        }
        return memberFeginService.deleteAddress(new Long[]{id});
    }

    @GetMapping("/orderPay/returnUrl")
    public String orderPay(@RequestParam(value = "orderSn",required = false) String orderSn,
                           @RequestParam(value = "out_trade_no",required = false) String out_trade_no){
        String sn = StringUtils.isNotBlank(orderSn) ? orderSn : out_trade_no;
        if (StringUtils.isNotBlank(sn)) {
            orderService.handleOrderComplete(sn);
        }
        return "redirect:http://order.ggg.com/list.html";
    }

    /**
     * 获取订单相关信息
     * 然后跳转到支付页面  tklalf8880@sandbox.com
     * @param orderSn
     * @return
     */
    @GetMapping(value = "/payOrder",produces = "text/html")
    @ResponseBody
    public String payOrder(@RequestParam("orderSn") String orderSn){
        // 根据订单编号查询出相关的订单信息，封装到PayVO中
        PayVo payVo = orderService.getOrderPay(orderSn);
        String pay = alipayTemplate.pay(payVo);
        //System.out.println(pay);
        return pay;
    }
}
