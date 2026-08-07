package com.liubo.domain.trade.service.settlement.factory;

import cn.bugstack.wrench.design.framework.link.model2.DynamicContext;
import cn.bugstack.wrench.design.framework.link.model2.LinkArmory;
import cn.bugstack.wrench.design.framework.link.model2.chain.BusinessLinkedList;
import com.liubo.domain.trade.model.entity.GroupBuyTeamEntity;
import com.liubo.domain.trade.model.entity.MarketPayOrderEntity;
import com.liubo.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import com.liubo.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import com.liubo.domain.trade.service.settlement.filter.EndRuleFilter;
import com.liubo.domain.trade.service.settlement.filter.OutTradeNoRuleFilter;
import com.liubo.domain.trade.service.settlement.filter.SCRuleFilter;
import com.liubo.domain.trade.service.settlement.filter.SettableRuleFilter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/7/31 00:02
 */
@Slf4j
@Service
public class TradeSettlementRuleFilterFactory {

    @Bean("tradeSettlementRuleFilter")
    public BusinessLinkedList<TradeSettlementRuleCommandEntity, TradeSettlementContext, TradeSettlementRuleFilterBackEntity> tradeRuleFilter(
            SCRuleFilter scRuleFilter, OutTradeNoRuleFilter outTradeNoRuleFilter,
            SettableRuleFilter settableRuleFilter, EndRuleFilter endRuleFilter) {

        LinkArmory<TradeSettlementRuleCommandEntity, TradeSettlementContext, TradeSettlementRuleFilterBackEntity> tradeRuleFilter =
                new LinkArmory<>("交易结算规则过滤链", scRuleFilter, outTradeNoRuleFilter, settableRuleFilter, endRuleFilter);
        return tradeRuleFilter.getLogicLink();
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TradeSettlementContext extends DynamicContext {
        private MarketPayOrderEntity marketPayOrderEntity;
        private GroupBuyTeamEntity groupBuyTeamEntity;
    }
}
