package com.liubo.domain.trade.model.entity;

import com.liubo.domain.trade.model.valobj.TradeOrderStatusVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author 68
 * 2026/7/27 08:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MarketPayOrderEntity {
    /**
     * 预购订单ID
     */
    private String orderId;
    /**
     * 原始价格
     */
    private BigDecimal originalPrice;
    /**
     * 折扣金额
     */
    private BigDecimal deductionPrice;
    /**
     * 支付金额
     */
    private BigDecimal payPrice;
    /**
     * 拼团id
     */
    private String teamId;
    /**
     * 交易订单状态
     */
    private TradeOrderStatusVO tradeOrderStatusVO;

    public boolean isNoPayTradeOrder() {
        return TradeOrderStatusVO.CREATE.equals(this.tradeOrderStatusVO);
    }
}
