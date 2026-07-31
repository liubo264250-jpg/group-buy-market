package com.liubo.api.dto;

import lombok.Data;

/**
 * @author 68
 * 2026/7/31 22:22
 */
@Data
public class GoodsMarketRequestDTO {
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 商品ID
     */
    private String goodsId;
    /**
     * 渠道
     */
    private String source;
    /**
     * 来源
     */
    private String channel;
}
