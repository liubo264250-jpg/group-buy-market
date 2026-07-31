package com.liubo.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 68
 * 2026/7/30 23:57
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeSettlementRuleCommandEntity {
    private String userId;
    private String outTradeNo;
    private String source;
    private String channel;
    private Date outTradeTime;
}
