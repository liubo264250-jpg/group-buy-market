package com.liubo.infrastructure.dao.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * @TableName group_buy_discount
 */
@TableName(value = "group_buy_discount")
@Data
public class GroupBuyDiscount {
    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 折扣ID
     */
    @TableField(value = "discount_id")
    private Integer discountId;

    /**
     * 折扣标题
     */
    @TableField(value = "discount_name")
    private String discountName;

    /**
     * 折扣描述
     */
    @TableField(value = "discount_desc")
    private String discountDesc;

    /**
     * 折扣类型（0:base、1:tag）
     */
    @TableField(value = "discount_type")
    private Integer discountType;

    /**
     * 营销优惠计划（ZJ:直减、MJ:满减、N元购）
     */
    @TableField(value = "market_plan")
    private String marketPlan;

    /**
     * 营销优惠表达式
     */
    @TableField(value = "market_expr")
    private String marketExpr;

    /**
     * 人群标签，特定优惠限定
     */
    @TableField(value = "tag_id")
    private String tagId;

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

    public static String cacheRedisKey(String discountId) {
        return "com.liubo.infrastructure.dao.po.GroupBuyDiscount_" + discountId;
    }
}