package com.liubo.domain.trade.adapter.repository;

import com.liubo.domain.trade.model.aggregate.GroupBuyOrderAggregate;
import com.liubo.domain.trade.model.entity.MarketPayOrderEntity;
import com.liubo.domain.trade.model.valobj.GroupBuyProgressVO;

/**
 * @author 68
 * 2026/7/27 08:53
 */
public interface ITradeOrderRepository {
    MarketPayOrderEntity queryNoPayMarketPayOrderByOutTradeNo(String userId, String outTradeNo);

    GroupBuyProgressVO queryGroupBuyProgress(String teamId);

    MarketPayOrderEntity lockMarketPayOrder(GroupBuyOrderAggregate groupBuyOrderAggregate);
}
