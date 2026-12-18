package com.ggg.mall.order.fegin;

import com.ggg.common.utils.R;
import com.ggg.mall.order.vo.MemberAddressVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@FeignClient("mall-member")
public interface MemberFeginService {

    @GetMapping("/member/memberreceiveaddress/{memberId}/address")
    public List<MemberAddressVo> getAddress(@PathVariable("memberId") Long memberId);

    @RequestMapping("/member/memberreceiveaddress/getAddressById/{id}")
    //@RequiresPermissions("member:memberreceiveaddress:info")
    public MemberAddressVo getAddressById(@PathVariable("id") Long id);

    @PostMapping("/member/memberreceiveaddress/save")
    public R saveAddress(@RequestBody MemberAddressVo address);

    @PostMapping("/member/memberreceiveaddress/delete")
    public R deleteAddress(@RequestBody Long[] ids);
}
