package com.liubo.domain.trade.model.entity;

import com.liubo.domain.trade.model.valobj.TradeRefundBehaviorVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 68
 * 2026/8/8 13:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeRefundBehaviorEntity {
    /**
     * 用户ID
     */
    private String userId;

    /**
     * 订单ID
     */
    private String orderId;

    /**
     * 组队ID
     */
    private String teamId;
    /**
     * 行为枚举
     */
    private TradeRefundBehaviorVO tradeRefundBehaviorVO;
}
