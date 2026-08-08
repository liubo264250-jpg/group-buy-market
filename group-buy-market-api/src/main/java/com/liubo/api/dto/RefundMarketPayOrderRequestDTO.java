package com.liubo.api.dto;

import lombok.Data;

/**
 * @author 68
 * 2026/8/8 23:31
 */
@Data
public class RefundMarketPayOrderRequestDTO {
    private String userId;
    private String outTradeNo;
    private String source;
    private String channel;
}
