package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 
 * @TableName notify_task
 */
@TableName(value ="notify_task")
@Data
public class NotifyTask {
    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 活动ID
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 拼单组队ID
     */
    @TableField(value = "team_id")
    private String teamId;

    /**
     * 回调接口
     */
    @TableField(value = "notify_url")
    private String notifyUrl;

    /** 回调种类 */
    @TableField(value = "notify_category")
    private String notifyCategory;

    /**
     * 回调次数
     */
    @TableField(value = "notify_count")
    private Integer notifyCount;

    /**
     * 回调状态【0初始、1完成、2重试、3失败】
     */
    @TableField(value = "notify_status")
    private Integer notifyStatus;

    /**
     * 参数对象
     */
    @TableField(value = "parameter_json")
    private String parameterJson;

    /**
     * 回调类型（HTTP、MQ
     */
    @TableField(value = "notify_type")
    private String notifyType;

    /**
     * 回调类型（HTTP、MQ
     */
    @TableField(value = "notify_mq")
    private String notifyMQ;

    /**
     * uuid
     */
    @TableField(value = "uuid")
    private String uuid;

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