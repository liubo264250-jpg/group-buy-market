package com.liubo.domain.trade.model.entity;

import com.liubo.domain.trade.model.valobj.NotifyConfigVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 68
 * 2026/7/27 08:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayActivityEntity {
    private String teamId;
    private Long activityId;
    private String activityName;
    /**
     * 活动开始时间
     */
    private Date startTime;

    /**
     * 活动结束时间
     */
    private Date endTime;
    /**
     * 拼团目标
     */
    private Integer targetCount;
    /**
     * 有效期时间
     */
    private Integer validTime;
    // 回调配置
    private NotifyConfigVO notifyConfigVO;
}
