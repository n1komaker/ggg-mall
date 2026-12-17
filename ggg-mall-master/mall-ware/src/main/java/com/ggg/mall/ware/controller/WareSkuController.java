package com.ggg.mall.ware.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.ggg.common.dto.SkuHasStockDto;
import com.ggg.common.exception.BizCodeEnume;
import com.ggg.common.exception.NoStockExecption;
import com.ggg.mall.ware.vo.WareSkuLockVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.ggg.mall.ware.entity.WareSkuEntity;
import com.ggg.mall.ware.service.WareSkuService;
import com.ggg.common.utils.PageUtils;
import com.ggg.common.utils.R;

@RestController
@RequestMapping("ware/waresku")
public class WareSkuController {
    @Autowired
    private WareSkuService wareSkuService;

    @PostMapping("/lock/order")
    public R orderLockStock(@RequestBody WareSkuLockVO vo){
        try {
            wareSkuService.orderLockStock(vo);
        }catch (NoStockExecption e){
            return R.error(BizCodeEnume.NO_STOCK_EXCEPTION.getCode(),BizCodeEnume.NO_STOCK_EXCEPTION.getMsg());
        }
        return R.ok();
    }

    @PostMapping("/unlock/order")
    public R unlockOrderStock(@RequestParam("orderSn") String orderSn) {
        wareSkuService.unlockOrderStock(orderSn);
        return R.ok();
    }

    @PostMapping("/deduct/order")
    public R deductOrderStock(@RequestParam("orderSn") String orderSn) {
        wareSkuService.deductOrderStock(orderSn);
        return R.ok();
    }

    @PostMapping("/hasStock")
    public List<SkuHasStockDto> getSkusHasStock(@RequestBody List<Long> skuIds){
        return wareSkuService.getSkusHasStock(skuIds);
    }

    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = wareSkuService.queryPage(params);
        return R.ok().put("page", page);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        WareSkuEntity wareSku = wareSkuService.getById(id);
        return R.ok().put("wareSku", wareSku);
    }

    @RequestMapping("/save")
    public R save(@RequestBody WareSkuEntity wareSku){
        wareSkuService.save(wareSku);
        return R.ok();
    }

    @RequestMapping("/update")
    public R update(@RequestBody WareSkuEntity wareSku){
        wareSkuService.updateById(wareSku);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        wareSkuService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }
}
