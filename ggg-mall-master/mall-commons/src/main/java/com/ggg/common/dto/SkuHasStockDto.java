package com.ggg.common.dto;

import lombok.Data;

@Data
public class SkuHasStockDto {

    private Long skuId;

    private Boolean hasStock;

    /** 当前可售库存数量（总库存 - 已锁定），用于下单确认页按购买数量精确校验 */
    private Long stock;
}
