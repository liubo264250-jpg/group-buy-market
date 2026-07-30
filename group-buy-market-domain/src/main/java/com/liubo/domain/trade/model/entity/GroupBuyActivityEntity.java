package com.liubo.domain.trade.model.entity;

import com.liubo.domain.trade.model.valobj.ActivityStatusVO;
import com.liubo.domain.trade.model.valobj.GroupTypeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 68
 * 2026/7/29 08:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupBuyActivityEntity {
    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 折扣ID
     */
    private String discountId;

    /**
     * 拼团方式（0自动成团、1达成目标拼团）
     */
    private GroupTypeVO groupType;

    /**
     * 拼团次数限制
     */
    private Integer takeLimitCount;

    /**
     * 拼团目标
     */
    private Integer target;

    /**
     * 拼团时长（分钟）
     */
    private Integer validTime;

    /**
     * 活动状态（0创建、1生效、2过期、3废弃）
     */
    private ActivityStatusVO status;

    /**
     * 活动开始时间
     */
    private Date startTime;

    /**
     * 活动结束时间
     */
    private Date endTime;

    /**
     * 人群标签规则标识
     */
    private String tagId;

    /**
     * 人群标签规则范围（多选；1可见限制、2参与限制）
     */
    private String tagScope;
}
