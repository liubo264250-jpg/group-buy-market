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
 * @TableName group_buy_order_list
 */
@TableName(value ="group_buy_order_list")
@Data
public class GroupBuyOrderList {
    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * 拼单组队ID
     */
    @TableField(value = "team_id")
    private String teamId;

    /**
     * 订单ID
     */
    @TableField(value = "order_id")
    private String orderId;

    /**
     * 活动ID
     */
    @TableField(value = "activity_id")
    private Long activityId;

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
     * 商品ID
     */
    @TableField(value = "goods_id")
    private String goodsId;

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
     * 支付金额
     */
    @TableField(value = "pay_price")
    private BigDecimal payPrice;

    /**
     * 状态；0初始锁定、1消费完成
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 外部交易单号-确保外部调用唯一幂等
     */
    @TableField(value = "out_trade_no")
    private String outTradeNo;

    /**
     * 交易时间
     */
    @TableField(value = "out_trade_time")
    private Date outTradeTime;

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