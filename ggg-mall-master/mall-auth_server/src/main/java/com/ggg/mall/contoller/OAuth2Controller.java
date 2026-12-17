package com.ggg.mall.contoller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ggg.common.constant.AuthConstant;
import com.ggg.common.utils.HttpUtils;
import com.ggg.common.utils.R;
import com.ggg.common.vo.MemberVO;
import com.ggg.mall.feign.MemberFeginService;
import com.ggg.mall.vo.SocialUser;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Controller
public class OAuth2Controller {

    private static final String WX_STATE_PREFIX = "oauth:wechat:state:";
    private static final String WX_MOCK_CODE_PREFIX = "oauth:wechat:mock_code:";
    private static final String WB_STATE_PREFIX = "oauth:weibo:state:";

    @Autowired
    private MemberFeginService memberFeginService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${wechat.oauth.mock-enabled:true}")
    private boolean wechatMockEnabled;

    @Value("${wechat.oauth.app-id:wx_local_demo_appid}")
    private String wechatAppId;

    @Value("${wechat.oauth.app-secret:wx_local_demo_secret}")
    private String wechatAppSecret;

    @Value("${wechat.oauth.redirect-uri:http://auth.ggg.com/oauth2/wechat/callback}")
    private String wechatRedirectUri;

    @Value("${wechat.oauth.authorize-url:https://open.weixin.qq.com/connect/qrconnect}")
    private String wechatAuthorizeUrl;

    @Value("${weibo.oauth.client-id:}")
    private String weiboClientId;

    @Value("${weibo.oauth.client-secret:}")
    private String weiboClientSecret;

    @Value("${weibo.oauth.redirect-uri:http://auth.ggg.com/oauth2/weibo/success}")
    private String weiboRedirectUri;

    /**
     * 1. 发起微信 OAuth2 登录：生成防 CSRF 的随机 state 写入 Redis，跳转授权页
     */
    @GetMapping("/oauth2/wechat/login")
    public String wechatLogin() throws Exception {
        String state = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(WX_STATE_PREFIX + state, "1", 5, TimeUnit.MINUTES);
        String encodedRedirect = URLEncoder.encode(wechatRedirectUri, StandardCharsets.UTF_8.name());

        if (wechatMockEnabled) {
            return "redirect:http://auth.ggg.com/oauth2/wechat/mock-qr?state=" + state;
        }
        String url = wechatAuthorizeUrl
                + "?appid=" + wechatAppId
                + "&redirect_uri=" + encodedRedirect
                + "&response_type=code"
                + "&scope=snsapi_login"
                + "&state=" + state
                + "#wechat_redirect";
        return "redirect:" + url;
    }

    /**
     * 2. 本地仿真微信扫码授权页（仅 mock-enabled=true 时使用）
     */
    @GetMapping("/oauth2/wechat/mock-qr")
    public String wechatMockQr(@RequestParam("state") String state, Model model) {
        if (!wechatMockEnabled) {
            return "redirect:http://auth.ggg.com/login.html";
        }
        model.addAttribute("state", state);
        return "wechat_mock";
    }

    /**
     * 3. 仿真页面点击「确认授权」：签发一次性授权码 code 存入 Redis，回调 /oauth2/wechat/callback
     */
    @PostMapping("/oauth2/wechat/mock-confirm")
    public String wechatMockConfirm(@RequestParam("state") String state,
                                    @RequestParam(value = "openid", required = false) String openid,
                                    @RequestParam(value = "nickname", required = false) String nickname) {
        if (!wechatMockEnabled) {
            return "redirect:http://auth.ggg.com/login.html";
        }
        String uid = StringUtils.isEmpty(openid) ? "o6_ggg_demo_wx001" : openid.trim();
        String name = StringUtils.isEmpty(nickname) ? "微信用户_ggg" : nickname.trim();

        String code = "wxmock_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        Map<String, String> payload = new HashMap<>();
        payload.put("openid", uid);
        payload.put("nickname", name);
        payload.put("header", "/static/index/img/touxiang.png");
        redisTemplate.opsForValue().set(WX_MOCK_CODE_PREFIX + code, JSON.toJSONString(payload), 2, TimeUnit.MINUTES);

        return "redirect:http://auth.ggg.com/oauth2/wechat/callback?code=" + code + "&state=" + state;
    }

    /**
     * 4. 微信 OAuth2 统一回调入口（仿真与真实微信共用同一套主链路）：
     *    校验 state -> code 换 access_token/openid -> 拉取 userinfo -> 调 mall-member 自动注册/登录 -> 写分布式 Session
     */
    @GetMapping("/oauth2/wechat/callback")
    public String wechatCallback(@RequestParam("code") String code,
                                 @RequestParam("state") String state,
                                 HttpSession session) throws Exception {
        // Step 1: 校验并一次性消费 Redis 中的 state，防止 CSRF 伪造回调
        String stateKey = WX_STATE_PREFIX + state;
        Boolean existed = redisTemplate.delete(stateKey);
        if (existed == null || !existed) {
            session.setAttribute(AuthConstant.AUTH_SESSION_MSG, "微信登录状态已过期或非法，请重试");
            return "redirect:http://auth.ggg.com/login.html";
        }

        SocialUser socialUser = new SocialUser();
        socialUser.setProvider("wechat");

        // Step 2: 用一次性 code 换取 access_token、openid 与用户信息
        if (wechatMockEnabled) {
            String codeKey = WX_MOCK_CODE_PREFIX + code;
            String raw = redisTemplate.opsForValue().get(codeKey);
            redisTemplate.delete(codeKey); // 授权码单次有效，消费即删
            if (StringUtils.isEmpty(raw)) {
                session.setAttribute(AuthConstant.AUTH_SESSION_MSG, "微信授权码已失效，请重新扫码");
                return "redirect:http://auth.ggg.com/login.html";
            }
            JSONObject obj = JSON.parseObject(raw);
            socialUser.setUid("wx_" + obj.getString("openid"));
            socialUser.setAccessToken("wx_mock_token_" + UUID.randomUUID().toString().replace("-", ""));
            socialUser.setExpiresIn(7200L);
            socialUser.setNickname(obj.getString("nickname"));
            socialUser.setHeader(obj.getString("header"));
            socialUser.setGender(1);
        } else {
            // 真实微信开放平台 OAuth2 交换 token
            Map<String, String> tokenQuery = new HashMap<>();
            tokenQuery.put("appid", wechatAppId);
            tokenQuery.put("secret", wechatAppSecret);
            tokenQuery.put("code", code);
            tokenQuery.put("grant_type", "authorization_code");
            HttpResponse tokenResp = HttpUtils.doGet("https://api.weixin.qq.com", "/sns/oauth2/access_token", "get", new HashMap<>(), tokenQuery);
            if (tokenResp.getStatusLine().getStatusCode() != 200) {
                return "redirect:http://auth.ggg.com/login.html";
            }
            JSONObject tokenJson = JSON.parseObject(EntityUtils.toString(tokenResp.getEntity(), StandardCharsets.UTF_8));
            String accessToken = tokenJson.getString("access_token");
            String openid = tokenJson.getString("openid");
            if (StringUtils.isEmpty(accessToken) || StringUtils.isEmpty(openid)) {
                return "redirect:http://auth.ggg.com/login.html";
            }
            socialUser.setUid("wx_" + openid);
            socialUser.setAccessToken(accessToken);
            socialUser.setExpiresIn(tokenJson.getLongValue("expires_in"));

            // 拉取微信用户昵称和头像
            Map<String, String> infoQuery = new HashMap<>();
            infoQuery.put("access_token", accessToken);
            infoQuery.put("openid", openid);
            infoQuery.put("lang", "zh_CN");
            HttpResponse infoResp = HttpUtils.doGet("https://api.weixin.qq.com", "/sns/userinfo", "get", new HashMap<>(), infoQuery);
            if (infoResp.getStatusLine().getStatusCode() == 200) {
                JSONObject infoJson = JSON.parseObject(EntityUtils.toString(infoResp.getEntity(), StandardCharsets.UTF_8));
                socialUser.setNickname(infoJson.getString("nickname"));
                socialUser.setHeader(infoJson.getString("headimgurl"));
                socialUser.setGender(infoJson.getInteger("sex"));
            }
        }

        // Step 3: 远程调用 mall-member 完成社交账号自动注册或登录
        R r = memberFeginService.socialLogin(socialUser);
        if (r == null || r.getCode() != 0) {
            session.setAttribute(AuthConstant.AUTH_SESSION_MSG, "微信登录失败，请稍后重试");
            return "redirect:http://auth.ggg.com/login.html";
        }

        // Step 4: 写入 Spring Session (Redis) 并重定向回商城首页
        String entityJson = (String) r.get("entity");
        MemberVO memberVO = JSON.parseObject(entityJson, MemberVO.class);
        session.setAttribute(AuthConstant.AUTH_SESSION_REDIS, memberVO);
        return "redirect:http://mall.ggg.com/home";
    }

    /**
     * 微博 OAuth2 登录入口：生成防 CSRF state 写入 Redis，再跳转微博官方授权页
     */
    @GetMapping("/oauth2/weibo/login")
    public String weiboLogin() throws Exception {
        String state = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(WB_STATE_PREFIX + state, "1", 5, TimeUnit.MINUTES);
        String encodedRedirect = URLEncoder.encode(weiboRedirectUri, StandardCharsets.UTF_8.name());
        String url = "https://api.weibo.com/oauth2/authorize"
                + "?client_id=" + weiboClientId
                + "&response_type=code"
                + "&redirect_uri=" + encodedRedirect
                + "&state=" + state;
        return "redirect:" + url;
    }

    /**
     * 微博 OAuth2 授权回调：校验 state -> code 换 token -> 拉取微博昵称/头像 -> 调 mall-member 自动注册/登录 -> 写 Session
     */
    @RequestMapping("/oauth2/weibo/success")
    public String weiboOAuth(@RequestParam("code") String code,
                             @RequestParam(value = "state", required = false) String state,
                             HttpSession session, HttpServletResponse response) throws Exception {
        // 1. 校验并一次性消费 Redis 中的 state，防止 CSRF 伪造回调
        if (StringUtils.isEmpty(state) || !Boolean.TRUE.equals(redisTemplate.delete(WB_STATE_PREFIX + state))) {
            session.setAttribute(AuthConstant.AUTH_SESSION_MSG, "微博登录状态已过期或非法，请重新授权");
            return "redirect:http://auth.ggg.com/login.html";
        }

        // 2. 用 code + client_id + client_secret 换取 access_token 与 uid
        Map<String, String> body = new HashMap<>();
        body.put("client_id", weiboClientId);
        body.put("client_secret", weiboClientSecret);
        body.put("grant_type", "authorization_code");
        body.put("redirect_uri", weiboRedirectUri);
        body.put("code", code);

        HttpResponse post = HttpUtils.doPost("https://api.weibo.com",
                "/oauth2/access_token",
                "post",
                new HashMap<>(),
                null,
                body);
        if (post.getStatusLine().getStatusCode() != 200) {
            session.setAttribute(AuthConstant.AUTH_SESSION_MSG, "微博换取令牌失败，请重试");
            return "redirect:http://auth.ggg.com/login.html";
        }

        String json = EntityUtils.toString(post.getEntity(), StandardCharsets.UTF_8);
        SocialUser socialUser = JSON.parseObject(json, SocialUser.class);
        String rawUid = socialUser.getUid();

        // 3. 在认证服务侧拉取微博昵称与头像（让 mall-member 与外部 OAuth 平台解耦）
        try {
            Map<String, String> userQuery = new HashMap<>();
            userQuery.put("access_token", socialUser.getAccessToken());
            userQuery.put("uid", rawUid);
            HttpResponse userResp = HttpUtils.doGet("https://api.weibo.com", "/2/users/show.json", "get", new HashMap<>(), userQuery);
            if (userResp.getStatusLine().getStatusCode() == 200) {
                JSONObject u = JSON.parseObject(EntityUtils.toString(userResp.getEntity(), StandardCharsets.UTF_8));
                socialUser.setNickname(u.getString("screen_name"));
                socialUser.setHeader(u.getString("profile_image_url"));
                socialUser.setGender("m".equals(u.getString("gender")) ? 1 : 0);
            }
        } catch (Exception ignored) {
        }

        // 4. 加 wb_ 渠道前缀避免与其他平台 UID 冲突，远程调用 mall-member 完成注册/登录
        socialUser.setUid("wb_" + rawUid);
        socialUser.setProvider("weibo");
        R r = memberFeginService.socialLogin(socialUser);
        if (r == null || r.getCode() != 0) {
            session.setAttribute(AuthConstant.AUTH_SESSION_MSG, "微博登录失败，请稍后重试");
            return "redirect:http://auth.ggg.com/login.html";
        }
        String entityJson = (String) r.get("entity");
        MemberVO memberVO = JSON.parseObject(entityJson, MemberVO.class);
        session.setAttribute(AuthConstant.AUTH_SESSION_REDIS, memberVO);
        return "redirect:http://mall.ggg.com/home";
    }
}
