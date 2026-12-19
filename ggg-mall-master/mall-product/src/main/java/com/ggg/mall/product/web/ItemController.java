package com.ggg.mall.product.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ggg.common.constant.AuthConstant;
import com.ggg.common.utils.R;
import com.ggg.common.vo.MemberVO;
import com.ggg.mall.product.entity.SkuInfoEntity;
import com.ggg.mall.product.entity.SkuSaleAttrValueEntity;
import com.ggg.mall.product.entity.SpuCommentEntity;
import com.ggg.mall.product.service.SkuInfoService;
import com.ggg.mall.product.service.SkuSaleAttrValueService;
import com.ggg.mall.product.service.SpuCommentService;
import com.ggg.mall.product.vo.SpuItemVO;
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * 商品详情的控制器
 */
@Controller
public class ItemController {

    @Autowired
    SkuInfoService skuInfoService;

    @Autowired
    SkuSaleAttrValueService skuSaleAttrValueService;

    @Autowired
    SpuCommentService spuCommentService;

    @Autowired
    org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    /**
     * 根据前端传递的SkuId我们需要查询出对有的商品信息
     * @param skuId
     * @return
     */
    @Trace
    @GetMapping("/{skuId}.html")
    public String item(@PathVariable Long skuId, Model model) throws ExecutionException, InterruptedException {
        SpuItemVO itemVO = skuInfoService.item(skuId);
        model.addAttribute("item",itemVO);
        return "item";
    }

    /**
     * 点击销售属性（颜色/版本）切换到同 SPU 下最匹配的 SKU：
     * 1. 优先匹配「刚点击的新属性 + 当前 SKU 的其他所有属性」完全一致的 SKU；
     * 2. 若该组合在库存表里不存在（如测试数据仅存在部分规格组合），则回退到重合度最高的 SKU，并附带 ?adjusted=1 提示用户。
     */
    @GetMapping("/sku/switch")
    public String switchSku(@RequestParam("spuId") Long spuId,
                            @RequestParam(value = "attrId", required = false) Long attrId,
                            @RequestParam("attrValue") String attrValue,
                            @RequestParam(value = "currentSkuId", required = false) Long currentSkuId) {
        String targetVal = attrValue == null ? "" : attrValue.trim();
        List<SkuInfoEntity> skus = skuInfoService.list(new QueryWrapper<SkuInfoEntity>().eq("spu_id", spuId));
        if (skus != null && !skus.isEmpty()) {
            List<Long> skuIds = skus.stream().map(SkuInfoEntity::getSkuId).collect(Collectors.toList());
            List<SkuSaleAttrValueEntity> allAttrs = skuSaleAttrValueService.list(
                    new QueryWrapper<SkuSaleAttrValueEntity>().in("sku_id", skuIds));

            // 按 skuId 分组：skuId -> { attrId -> attrValue }
            Map<Long, Map<Long, String>> skuAttrMap = new HashMap<>();
            for (SkuSaleAttrValueEntity e : allAttrs) {
                if (e.getAttrId() == null || e.getAttrValue() == null) continue;
                skuAttrMap.computeIfAbsent(e.getSkuId(), k -> new HashMap<>())
                        .put(e.getAttrId(), e.getAttrValue().trim());
            }

            // 构造期望的属性组合：保留 currentSkuId 的其他维度，仅替换当前点击的维度
            Map<Long, String> desired = new HashMap<>();
            if (currentSkuId != null && skuAttrMap.containsKey(currentSkuId)) {
                desired.putAll(skuAttrMap.get(currentSkuId));
            }
            Long clickedAttrId = attrId;
            if (clickedAttrId == null) {
                for (SkuSaleAttrValueEntity e : allAttrs) {
                    if (e.getAttrValue() != null && e.getAttrValue().trim().equals(targetVal)) {
                        clickedAttrId = e.getAttrId();
                        break;
                    }
                }
            }
            if (clickedAttrId != null) {
                desired.put(clickedAttrId, targetVal);
            }

            // 在包含所点击属性的候选 SKU 中，选择与 desired 重合维度最多的那个
            Long bestSkuId = null;
            int bestScore = -1;
            int totalDims = desired.size();
            for (Map.Entry<Long, Map<Long, String>> entry : skuAttrMap.entrySet()) {
                Map<Long, String> attrs = entry.getValue();
                boolean hasClicked = clickedAttrId != null
                        ? targetVal.equals(attrs.get(clickedAttrId))
                        : attrs.containsValue(targetVal);
                if (!hasClicked) continue;

                int score = 0;
                for (Map.Entry<Long, String> d : desired.entrySet()) {
                    if (Objects.equals(d.getValue(), attrs.get(d.getKey()))) {
                        score++;
                    }
                }
                if (score > bestScore) {
                    bestScore = score;
                    bestSkuId = entry.getKey();
                }
            }

            if (bestSkuId != null) {
                boolean adjusted = totalDims > 1 && bestScore < totalDims;
                return "redirect:http://item.ggg.com/" + bestSkuId + ".html" + (adjusted ? "?adjusted=1" : "");
            }
        }
        Long fallback = currentSkuId != null ? currentSkuId : 101L;
        return "redirect:http://item.ggg.com/" + fallback + ".html";
    }

    /**
     * 无刷新切换 SKU 的 JSON 接口（供详情页 AJAX + history.pushState 使用）
     */
    @GetMapping("/sku/switch/json")
    @ResponseBody
    public R switchSkuJson(@RequestParam("spuId") Long spuId,
                           @RequestParam(value = "attrId", required = false) Long attrId,
                           @RequestParam("attrValue") String attrValue,
                           @RequestParam(value = "currentSkuId", required = false) Long currentSkuId,
                           HttpSession session) throws ExecutionException, InterruptedException {
        String targetVal = attrValue == null ? "" : attrValue.trim();
        Long bestSkuId = currentSkuId != null ? currentSkuId : 101L;
        boolean adjusted = false;

        List<SkuInfoEntity> skus = skuInfoService.list(new QueryWrapper<SkuInfoEntity>().eq("spu_id", spuId));
        if (skus != null && !skus.isEmpty()) {
            List<Long> skuIds = skus.stream().map(SkuInfoEntity::getSkuId).collect(Collectors.toList());
            List<SkuSaleAttrValueEntity> allAttrs = skuSaleAttrValueService.list(
                    new QueryWrapper<SkuSaleAttrValueEntity>().in("sku_id", skuIds));

            Map<Long, Map<Long, String>> skuAttrMap = new HashMap<>();
            for (SkuSaleAttrValueEntity e : allAttrs) {
                if (e.getAttrId() == null || e.getAttrValue() == null) continue;
                skuAttrMap.computeIfAbsent(e.getSkuId(), k -> new HashMap<>())
                        .put(e.getAttrId(), e.getAttrValue().trim());
            }

            Map<Long, String> desired = new HashMap<>();
            if (currentSkuId != null && skuAttrMap.containsKey(currentSkuId)) {
                desired.putAll(skuAttrMap.get(currentSkuId));
            }
            Long clickedAttrId = attrId;
            if (clickedAttrId == null) {
                for (SkuSaleAttrValueEntity e : allAttrs) {
                    if (e.getAttrValue() != null && e.getAttrValue().trim().equals(targetVal)) {
                        clickedAttrId = e.getAttrId();
                        break;
                    }
                }
            }
            if (clickedAttrId != null) {
                desired.put(clickedAttrId, targetVal);
            }

            Long matchedId = null;
            int bestScore = -1;
            int totalDims = desired.size();
            for (Map.Entry<Long, Map<Long, String>> entry : skuAttrMap.entrySet()) {
                Map<Long, String> attrs = entry.getValue();
                boolean hasClicked = clickedAttrId != null
                        ? targetVal.equals(attrs.get(clickedAttrId))
                        : attrs.containsValue(targetVal);
                if (!hasClicked) continue;

                int score = 0;
                for (Map.Entry<Long, String> d : desired.entrySet()) {
                    if (Objects.equals(d.getValue(), attrs.get(d.getKey()))) {
                        score++;
                    }
                }
                if (score > bestScore) {
                    bestScore = score;
                    matchedId = entry.getKey();
                }
            }
            if (matchedId != null) {
                bestSkuId = matchedId;
                adjusted = totalDims > 1 && bestScore < totalDims;
            }
        }

        SpuItemVO vo = skuInfoService.item(bestSkuId);
        boolean itemFollowed = false;
        MemberVO loginUser = (MemberVO) session.getAttribute(AuthConstant.AUTH_SESSION_REDIS);
        if (loginUser != null) {
            Integer cnt = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM pms_member_favorite WHERE member_id=? AND target_type=1 AND target_id=?",
                    Integer.class, loginUser.getId(), bestSkuId);
            itemFollowed = cnt != null && cnt > 0;
        }
        return R.ok()
                .put("skuId", bestSkuId)
                .put("adjusted", adjusted)
                .put("item", vo)
                .put("itemFollowed", itemFollowed);
    }

    /**
     * 登录用户发表真实商品评价，写入 pms_spu_comment 表
     */
    @PostMapping("/item/comment/add")
    @ResponseBody
    public R addComment(@RequestParam("skuId") Long skuId,
                        @RequestParam("spuId") Long spuId,
                        @RequestParam(value = "star", defaultValue = "5") Integer star,
                        @RequestParam("content") String content,
                        @RequestParam(value = "spuAttributes", required = false) String spuAttributes,
                        HttpSession session) {
        MemberVO loginUser = (MemberVO) session.getAttribute(AuthConstant.AUTH_SESSION_REDIS);
        if (loginUser == null) {
            return R.error(401, "请先登录后再发表评价");
        }
        String text = content == null ? "" : content.trim();
        if (text.isEmpty() || text.length() > 500) {
            return R.error(400, "评价内容不能为空且不超过500字");
        }
        int validStar = star == null ? 5 : Math.max(1, Math.min(5, star));
        SpuCommentEntity entity = new SpuCommentEntity();
        entity.setSkuId(skuId);
        entity.setSpuId(spuId);
        entity.setMemberNickName(loginUser.getNickname() != null ? loginUser.getNickname() : loginUser.getUsername());
        entity.setStar(validStar);
        entity.setContent(text);
        entity.setSpuAttributes(spuAttributes != null ? spuAttributes : "");
        entity.setCreateTime(new Date());
        entity.setShowStatus(1);
        entity.setLikesCount(0);
        entity.setReplyCount(0);
        entity.setCommentType(0);
        entity.setResources("");
        spuCommentService.save(entity);
        return R.ok().put("comment", entity);
    }

    /**
     * 查询当前登录用户对某商品与店铺的真实收藏/关注状态（持久化于 pms_member_favorite）
     */
    @GetMapping("/item/favorite/status")
    @ResponseBody
    public R favoriteStatus(@RequestParam("skuId") Long skuId,
                            @RequestParam(value = "shopId", defaultValue = "1") Long shopId,
                            HttpSession session) {
        MemberVO loginUser = (MemberVO) session.getAttribute(AuthConstant.AUTH_SESSION_REDIS);
        if (loginUser == null) {
            return R.ok().put("itemFollowed", false).put("shopFollowed", false);
        }
        Integer itemCnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pms_member_favorite WHERE member_id=? AND target_type=1 AND target_id=?",
                Integer.class, loginUser.getId(), skuId);
        Integer shopCnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pms_member_favorite WHERE member_id=? AND target_type=2 AND target_id=?",
                Integer.class, loginUser.getId(), shopId);
        return R.ok()
                .put("itemFollowed", itemCnt != null && itemCnt > 0)
                .put("shopFollowed", shopCnt != null && shopCnt > 0);
    }

    /**
     * 切换关注商品（targetType=1）或关注店铺（targetType=2），真实写入/删除 MySQL
     */
    @PostMapping("/item/favorite/toggle")
    @ResponseBody
    public R toggleFavorite(@RequestParam("targetType") Integer targetType,
                            @RequestParam("targetId") Long targetId,
                            @RequestParam(value = "targetTitle", required = false, defaultValue = "") String targetTitle,
                            @RequestParam(value = "targetImg", required = false, defaultValue = "") String targetImg,
                            @RequestParam(value = "targetPrice", required = false, defaultValue = "0") java.math.BigDecimal targetPrice,
                            HttpSession session) {
        MemberVO loginUser = (MemberVO) session.getAttribute(AuthConstant.AUTH_SESSION_REDIS);
        if (loginUser == null) {
            return R.error(401, "请先登录后再关注");
        }
        Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pms_member_favorite WHERE member_id=? AND target_type=? AND target_id=?",
                Integer.class, loginUser.getId(), targetType, targetId);
        if (cnt != null && cnt > 0) {
            jdbcTemplate.update(
                    "DELETE FROM pms_member_favorite WHERE member_id=? AND target_type=? AND target_id=?",
                    loginUser.getId(), targetType, targetId);
            return R.ok().put("followed", false);
        } else {
            jdbcTemplate.update(
                    "INSERT INTO pms_member_favorite (member_id, target_type, target_id, target_title, target_img, target_price) VALUES (?,?,?,?,?,?)",
                    loginUser.getId(), targetType, targetId, targetTitle, targetImg, targetPrice);
            return R.ok().put("followed", true);
        }
    }

    /**
     * 获取当前登录用户的真实关注列表
     */
    @GetMapping("/item/favorite/list")
    @ResponseBody
    public R listFavorites(HttpSession session) {
        MemberVO loginUser = (MemberVO) session.getAttribute(AuthConstant.AUTH_SESSION_REDIS);
        if (loginUser == null) {
            return R.error(401, "未登录");
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, target_type, target_id, target_title, target_img, target_price, create_time " +
                "FROM pms_member_favorite WHERE member_id=? ORDER BY id DESC LIMIT 50",
                loginUser.getId());
        return R.ok().put("list", rows);
    }
}
