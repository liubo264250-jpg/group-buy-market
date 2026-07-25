package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 人群标签任务
 * @TableName crowd_tags_job
 */
@TableName(value ="crowd_tags_job")
@Data
public class CrowdTagsJob {
    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 标签ID
     */
    @TableField(value = "tag_id")
    private String tagId;

    /**
     * 批次ID
     */
    @TableField(value = "batch_id")
    private String batchId;

    /**
     * 标签类型（参与量、消费金额）
     */
    @TableField(value = "tag_type")
    private Integer tagType;

    /**
     * 标签规则（限定类型 N次）
     */
    @TableField(value = "tag_rule")
    private String tagRule;

    /**
     * 统计数据，开始时间
     */
    @TableField(value = "stat_start_time")
    private Date statStartTime;

    /**
     * 统计数据，结束时间
     */
    @TableField(value = "stat_end_time")
    private Date statEndTime;

    /**
     * 状态；0初始、1计划（进入执行阶段）、2重置、3完成
     */
    @TableField(value = "status")
    private Integer status;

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