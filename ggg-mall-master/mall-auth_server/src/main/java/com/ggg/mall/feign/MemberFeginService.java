package com.ggg.mall.feign;

import com.ggg.common.utils.R;
import com.ggg.mall.vo.LoginVo;
import com.ggg.mall.vo.SocialUser;
import com.ggg.mall.vo.UserRegisterVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 会员服务
 */
@FeignClient("mall-member")
public interface MemberFeginService {
    @PostMapping("/member/member/register")
    public R register(@RequestBody UserRegisterVo vo);


    @RequestMapping("/member/member/login")
    public R login(@RequestBody LoginVo vo);

    @RequestMapping("/member/member/oauth2/login")
    public R socialLogin(@RequestBody SocialUser vo);
}
