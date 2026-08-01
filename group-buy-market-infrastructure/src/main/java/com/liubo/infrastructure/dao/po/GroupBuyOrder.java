package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 *
 * @TableName group_buy_order
 */
@TableName(value = "group_buy_order")
@Data
public class GroupBuyOrder {
    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 拼单组队ID
     */
    @TableField(value = "team_id")
    private String teamId;

    /**
     * 活动ID
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 渠道
     */
    @TableField(value = "source")
    private String source;

    /**
     * 来源
     */
    @TableField(value = "channel")
    private String channel;

    /**
     * 原始价格
     */
    @TableField(value = "original_price")
    private BigDecimal originalPrice;

    /**
     * 折扣金额
     */
    @TableField(value = "deduction_price")
    private BigDecimal deductionPrice;

    /**
     * 支付价格
     */
    @TableField(value = "pay_price")
    private BigDecimal payPrice;

    /**
     * 目标数量
     */
    @TableField(value = "target_count")
    private Integer targetCount;

    /**
     * 完成数量
     */
    @TableField(value = "complete_count")
    private Integer completeCount;

    /**
     * 锁单数量
     */
    @TableField(value = "lock_count")
    private Integer lockCount;

    /**
     * 状态（0-拼单中、1-完成、2-失败）
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 有效开始时间
     */
    @TableField(value = "valid_start_time")
    private Date validStartTime;

    /**
     * 有效结束时间
     */
    @TableField(value = "valid_end_time")
    private Date validEndTime;

    /**
     * 回调接口
     */
    @TableField(value = "notify_url")
    private String notifyUrl;
    /**
     * 回调类型（HTTP、MQ
     */
    @TableField(value = "notify_type")
    private String notifyType;
    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;
}