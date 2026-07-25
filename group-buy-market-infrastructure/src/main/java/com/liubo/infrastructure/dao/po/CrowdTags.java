package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 人群标签
 * @TableName crowd_tags
 */
@TableName(value ="crowd_tags")
@Data
public class CrowdTags {
    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 人群ID
     */
    @TableField(value = "tag_id")
    private String tagId;

    /**
     * 人群名称
     */
    @TableField(value = "tag_name")
    private String tagName;

    /**
     * 人群描述
     */
    @TableField(value = "tag_desc")
    private String tagDesc;

    /**
     * 人群标签统计量
     */
    @TableField(value = "statistics")
    private Integer statistics;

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