package com.liubo.domain.trade.service;

import com.liubo.domain.trade.model.entity.MarketPayOrderEntity;
import com.liubo.domain.trade.model.entity.PayActivityEntity;
import com.liubo.domain.trade.model.entity.PayDiscountEntity;
import com.liubo.domain.trade.model.entity.UserEntity;
import com.liubo.domain.trade.model.valobj.GroupBuyProgressVO;

/**
 * @author 68
 * 2026/7/27 08:24
 */
public interface ITradeOrderService {
    /**
     * 查询未支付的拼团订单
     *
     * @param userId
     * @param outTradeNo
     * @return
     */
    MarketPayOrderEntity queryNoPayMarketPayOrderByOutTradeNo(String userId, String outTradeNo);

    /**
     * 查询拼团进度
     *
     * @param teamId
     * @return
     */
    GroupBuyProgressVO queryGroupBuyProgress(String teamId);

    /**
     * 锁定营销优惠支付订单
     *
     * @param userEntity
     * @param payActivityEntity
     * @param payDiscountEntity
     * @return
     */
    MarketPayOrderEntity lockMarketPayOrder(UserEntity userEntity, PayActivityEntity payActivityEntity, PayDiscountEntity payDiscountEntity) throws Exception;
}
