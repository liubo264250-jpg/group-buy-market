package com.liubo.domain.trade.service;

import com.liubo.domain.trade.model.entity.NotifyTaskEntity;
import com.liubo.domain.trade.model.entity.TradePaySettlementEntity;
import com.liubo.domain.trade.model.entity.TradePaySuccessEntity;

import java.util.Map;

/**
 * @author 68
 * 2026/7/30 09:00
 */
public interface ITradeSettlementOrderService {
    /**
     * 营销结算
     *
     * @param tradePaySuccessEntity
     * @return
     */
    TradePaySettlementEntity settlementMarketPayOrder(TradePaySuccessEntity tradePaySuccessEntity) throws Exception;

    Map<String, Integer> execSettlementNotifyJob() throws Exception;

    Map<String, Integer> execSettlementNotifyJob(String teamId) throws Exception;

    Map<String, Integer> execSettlementNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception;
}
