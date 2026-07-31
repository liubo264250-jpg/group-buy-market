package com.liubo.api.dto;

import lombok.Data;

import java.util.Date;

/**
 * @author 68
 * 2026/7/31 23:08
 */
@Data
public class SettlementMarketPayOrderRequestDTO {
    /**
     * 渠道
     */
    private String source;
    /**
     * 来源
     */
    private String channel;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 外部交易单号
     */
    private String outTradeNo;
    /**
     * 外部交易时间
     */
    private Date outTradeTime;
}
