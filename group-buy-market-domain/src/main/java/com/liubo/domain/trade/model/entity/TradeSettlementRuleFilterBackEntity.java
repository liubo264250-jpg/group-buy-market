package com.liubo.domain.trade.model.entity;

import com.liubo.domain.trade.model.valobj.GroupBuyTeamStatusVO;
import com.liubo.domain.trade.model.valobj.NotifyConfigVO;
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
public class TradeSettlementRuleFilterBackEntity {
    private String source;
    private String channel;
    private String userId;
    private String teamId;
    private Long activityId;
    private Integer targetCount;
    private Integer completeCount;
    private Integer lockCount;
    private GroupBuyTeamStatusVO status;
    private String outTradeNo;
    private Date validStartTime;
    private Date validEndTime;
    /** 回调配置 */
    private NotifyConfigVO notifyConfigVO;
}
