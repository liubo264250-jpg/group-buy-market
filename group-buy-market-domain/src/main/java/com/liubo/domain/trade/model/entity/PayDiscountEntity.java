package com.liubo.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author 68
 * 2026/7/27 08:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayDiscountEntity {
    private String source;
    private String channel;
    private String goodsId;
    /**
     * 商品名称
     */
    private String goodsName;
    /**
     * 原始价格
     */
    private BigDecimal originalPrice;
    /**
     * 折扣价格
     */
    private BigDecimal deductionPrice;
    /**
     * 支付金额
     */
    private BigDecimal payPrice;
    /**
     * 外部交易单号-确保外部调用唯一幂等
     */
    private String outTradeNo;
}
