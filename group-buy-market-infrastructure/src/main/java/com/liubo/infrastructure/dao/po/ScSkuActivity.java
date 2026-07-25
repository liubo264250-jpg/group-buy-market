package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 渠道商品活动配置关联表
 * @TableName sc_sku_activity
 */
@TableName(value ="sc_sku_activity")
@Data
public class ScSkuActivity {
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