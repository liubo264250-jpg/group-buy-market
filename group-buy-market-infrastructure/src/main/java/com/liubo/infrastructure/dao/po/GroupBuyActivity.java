package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 拼团活动
 * @TableName group_buy_activity
 */
@TableName(value ="group_buy_activity")
@Data
public class GroupBuyActivity {
    /**
     * 自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动ID
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 活动ID
     */
    @TableField(value = "activity_name")
    private String activityName;

    /**
     * 来源
     */
    @TableField(value = "source")
    private String source;

    /**
     * 渠道
     */
    @TableField(value = "channel")
    private String channel;

    /**
     * 商品ID
     */
    @TableField(value = "goods_id")
    private String goodsId;

    /**
     * 折扣ID
     */
    @TableField(value = "discount_id")
    private String discountId;

    /**
     * 拼团方式（0自动成团、1达成目标拼团）
     */
    @TableField(value = "group_type")
    private Integer groupType;

    /**
     * 拼团次数限制
     */
    @TableField(value = "take_limit_count")
    private Integer takeLimitCount;

    /**
     * 拼团目标
     */
    @TableField(value = "target")
    private Integer target;

    /**
     * 拼团时长（分钟）
     */
    @TableField(value = "valid_time")
    private Integer validTime;

    /**
     * 活动状态（0创建、1生效、2过期、3废弃）
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 活动开始时间
     */
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 活动结束时间
     */
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 人群标签规则标识
     */
    @TableField(value = "tag_id")
    private String tagId;

    /**
     * 人群标签规则范围（多选；1可见限制、2参与限制）
     */
    @TableField(value = "tag_scope")
    private String tagScope;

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