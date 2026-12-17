package com.ggg.mall.member.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ggg.common.utils.HttpUtils;
import com.ggg.mall.member.entity.MemberLevelEntity;
import com.ggg.mall.member.exception.PhoneExsitExecption;
import com.ggg.mall.member.exception.UsernameExsitException;
import com.ggg.mall.member.service.MemberLevelService;
import com.ggg.mall.member.vo.MemberLoginVO;
import com.ggg.mall.member.vo.MemberReigerVO;
import com.ggg.mall.member.vo.SocialUser;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.codec.digest.Md5Crypt;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ggg.common.utils.PageUtils;
import com.ggg.common.utils.Query;

import com.ggg.mall.member.dao.MemberDao;
import com.ggg.mall.member.entity.MemberEntity;
import com.ggg.mall.member.service.MemberService;


@Service("memberService")
public class MemberServiceImpl extends ServiceImpl<MemberDao, MemberEntity> implements MemberService {

    @Autowired
    MemberLevelService memberLevelService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<MemberEntity> page = this.page(
                new Query<MemberEntity>().getPage(params),
                new QueryWrapper<MemberEntity>()
        );

        return new PageUtils(page);
    }

    /**
     * 完成会员的注册功能
     * @param vo
     */
    @Override
    public void register(MemberReigerVO vo) throws PhoneExsitExecption,UsernameExsitException{
        MemberEntity entity = new MemberEntity();
        // 设置会员等级 默认值
        MemberLevelEntity memberLevelEntity = memberLevelService.queryMemberLevelDefault();
        entity.setLevelId(memberLevelEntity.getId()); // 设置默认的会员等级

        // 校验账号唯一；手机号为选填，仅在填写时校验唯一性
        checkUsernameUnique(vo.getUserName());
        if (!org.springframework.util.StringUtils.isEmpty(vo.getPhone())) {
            checkPhoneUnique(vo.getPhone());
            entity.setMobile(vo.getPhone());
        }

        entity.setUsername(vo.getUserName());
        entity.setNickname(vo.getUserName());
        entity.setStatus(1);
        entity.setCreateTime(new java.util.Date());

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encode = encoder.encode(vo.getPassword());
        // 需要对密码做加密处理
        entity.setPassword(encode);
         // 设置其他的默认值
        this.save(entity);
    }

    @Override
    public MemberEntity login(MemberLoginVO vo) {
        // 1.根据账号或者手机号来查询会员信息
        MemberEntity entity = this.getOne(new QueryWrapper<MemberEntity>()
                .eq("username", vo.getUserName())
                .or()
                .eq("mobile", vo.getUserName()));
        if(entity != null){
            // 2.如果账号或者手机号存在 然后根据密码加密后的校验来判断是否登录成功
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            boolean matches = encoder.matches(vo.getPassword(), entity.getPassword());
            if(matches){
                // 表明登录成功
                return entity;
            }
        }
        return null;
    }

    /**
     * 社交登录
     * @param vo
     * @return
     */
    @Override
    public MemberEntity login(SocialUser vo) {
        String uid = vo.getUid();
        // 如果该用户是第一次社交登录，那么需要注册
        // 如果不是第一次社交登录 那么就更新相关信息 登录功能
        MemberEntity memberEntity = this.getOne(new QueryWrapper<MemberEntity>().eq("social_uid", uid));
        if(memberEntity != null){
            // 说明当前用户已经注册过了 更新token和过期时间
            MemberEntity entity = new MemberEntity();
            entity.setId(memberEntity.getId());
            entity.setAccessToken(vo.getAccessToken());
            entity.setExpiresIn(vo.getExpiresIn());
            this.updateById(entity);
            // 在返回的登录用户信息中我们同步的也保存 token和过期时间
            memberEntity.setAccessToken(vo.getAccessToken());
            memberEntity.setExpiresIn(vo.getExpiresIn());
            return memberEntity;
        }
        // 表示用户是第一提交，那么我们就需要对应的来注册
        MemberEntity entity = new MemberEntity();
        entity.setAccessToken(vo.getAccessToken());
        entity.setExpiresIn(vo.getExpiresIn());
        entity.setSocialUid(vo.getUid());
        entity.setUsername(vo.getUid());
        entity.setStatus(1);
        entity.setCreateTime(new java.util.Date());
        MemberLevelEntity defaultLevel = memberLevelService.queryMemberLevelDefault();
        if (defaultLevel != null) {
            entity.setLevelId(defaultLevel.getId());
        }

        // 优先使用第三方登录（如微信 OAuth2）已拉取好的昵称/头像，避免硬耦合微博接口
        if (!org.springframework.util.StringUtils.isEmpty(vo.getNickname())) {
            entity.setNickname(vo.getNickname());
            entity.setHeader(vo.getHeader());
            entity.setGender(vo.getGender() != null ? vo.getGender() : 1);
        } else if (!"wechat".equalsIgnoreCase(vo.getProvider())) {
            // 兼容原微博登录：通过 token 调用微博接口获取昵称与性别
            try {
                Map<String,String> querys = new HashMap<>();
                querys.put("access_token",vo.getAccessToken());
                querys.put("uid",vo.getUid());
                HttpResponse response = HttpUtils.doGet("https://api.weibo.com"
                        , "/2/users/show.json"
                        , "get"
                        , new HashMap<>()
                        , querys
                );
                if(response.getStatusLine().getStatusCode() == 200){
                    String json = EntityUtils.toString(response.getEntity());
                    JSONObject jsonObject = JSON.parseObject(json);
                    String nickName = jsonObject.getString("screen_name");
                    String gender = jsonObject.getString("gender");
                    entity.setNickname(nickName);
                    entity.setGender("m".equals(gender)?1:0);
                }
            }catch (Exception e){

            }
        }
        if (org.springframework.util.StringUtils.isEmpty(entity.getNickname())) {
            entity.setNickname("ggg用户_" + vo.getUid().substring(Math.max(0, vo.getUid().length() - 6)));
        }
        // 注册用户信息
        this.save(entity);
        return entity;
    }

    /**
     * 校验手机号是否存在
     * @param phone
     * @throws PhoneExsitExecption
     */
    private void checkPhoneUnique(String phone) throws PhoneExsitExecption {
        int mobile = this.count(new QueryWrapper<MemberEntity>().eq("mobile", phone));
        if(mobile > 0){
            // 说明手机号是存在的
            throw new PhoneExsitExecption();
        }
    }

    /**
     * 校验账号是否存在
     * @param userName
     * @throws UsernameExsitException
     */
    private void checkUsernameUnique(String userName) throws UsernameExsitException {
        int username = this.count(new QueryWrapper<MemberEntity>().eq("username", userName));
        if(username > 0){
            throw new UsernameExsitException();
        }
    }

}