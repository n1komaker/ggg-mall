package com.ggg.mall.order.web;

import com.ggg.mall.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@Controller
public class OrderPayListener {

    @Autowired
    private OrderService orderService;

    @ResponseBody
    @RequestMapping("/payed/notify")
    public String handleAlipayed(HttpServletRequest request) {
        String outTradeNo = request.getParameter("out_trade_no");
        String tradeStatus = request.getParameter("trade_status");
        if (!StringUtils.isEmpty(outTradeNo)
                && ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus))) {
            orderService.handleOrderComplete(outTradeNo);
        }
        return "success";
    }
}
