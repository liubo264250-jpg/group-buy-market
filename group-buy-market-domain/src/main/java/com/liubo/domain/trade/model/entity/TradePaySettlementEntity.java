package com.liubo.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 68
 * 2026/7/30 09:01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradePaySettlementEntity {
    private String source;
    private String channel;
    private String userId;
    /**
     * 拼团id
     */
    private String teamId;
    /**
     * 活动ID
     */
    private Long activityId;
    private String outTradeNo;
}
