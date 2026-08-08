package com.liubo.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 68
 * 2026/8/8 14:42
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeRefundOrderEntity {
    private Long activityId;
    private String userId;
    private String teamId;
    private String orderId;
    private String outTradeNo;
}
