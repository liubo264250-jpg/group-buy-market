package com.liubo.domain.trade.service.refund.factory;

import cn.bugstack.wrench.design.framework.link.model2.DynamicContext;
import cn.bugstack.wrench.design.framework.link.model2.LinkArmory;
import cn.bugstack.wrench.design.framework.link.model2.chain.BusinessLinkedList;
import com.liubo.domain.trade.model.entity.GroupBuyTeamEntity;
import com.liubo.domain.trade.model.entity.MarketPayOrderEntity;
import com.liubo.domain.trade.model.entity.TradeRefundBehaviorEntity;
import com.liubo.domain.trade.model.entity.TradeRefundCommandEntity;
import com.liubo.domain.trade.service.refund.filter.DataNodeFilter;
import com.liubo.domain.trade.service.refund.filter.RefundOrderNodeFilter;
import com.liubo.domain.trade.service.refund.filter.UniqueRefundNodeFilter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/8/8 22:29
 */
@Slf4j
@Service
public class TradeRefundOrderRuleFactory {
    @Bean("tradeRefundRuleFilter")
    public BusinessLinkedList<TradeRefundCommandEntity, TradeRefundOrderContext, TradeRefundBehaviorEntity> tradeRefundRuleFilter(
            DataNodeFilter dataNodeFilter,
            UniqueRefundNodeFilter uniqueRefundNodeFilter,
            RefundOrderNodeFilter refundOrderNodeFilter) {

        // 组装链
        LinkArmory<TradeRefundCommandEntity, TradeRefundOrderContext, TradeRefundBehaviorEntity> linkArmory =
                new LinkArmory<>("退单规则过滤链",
                        dataNodeFilter,
                        uniqueRefundNodeFilter,
                        refundOrderNodeFilter);

        // 链对象
        return linkArmory.getLogicLink();
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TradeRefundOrderContext extends DynamicContext {

        private MarketPayOrderEntity marketPayOrderEntity;

        private GroupBuyTeamEntity groupBuyTeamEntity;

    }
}
