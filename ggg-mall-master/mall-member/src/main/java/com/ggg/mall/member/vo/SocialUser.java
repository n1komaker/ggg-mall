package com.ggg.mall.member.vo;

import lombok.Data;

@Data
public class SocialUser {
   /* {
        "access_token": "2.00SiqJOGBocAMBae9d103cb3UvLrXE",
            "remind_in": "157679999",
            "expires_in": 157679999,
            "uid": "5706013282",
            "isRealName": "true"
    }*/

    private String accessToken; // token信息
    private long remindIn;
    private long expiresIn; // 过期时间
    private String uid; // uid 用户识别编号（微信带 wx_ 前缀）
    private boolean isRealName;
    private String nickname; // 第三方昵称
    private String header;   // 第三方头像
    private Integer gender;  // 性别 1男 0女
    private String provider; // 渠道：wechat / weibo

}
