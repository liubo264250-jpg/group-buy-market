package com.liubo.domain.trade.service;

import com.liubo.domain.trade.model.entity.TradePaySettlementEntity;
import com.liubo.domain.trade.model.entity.TradePaySuccessEntity;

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
}
