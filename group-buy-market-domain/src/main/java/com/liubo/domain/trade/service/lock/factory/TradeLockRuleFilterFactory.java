package com.liubo.domain.trade.service.lock.factory;

import cn.hutool.core.util.StrUtil;
import com.liubo.domain.trade.model.entity.GroupBuyActivityEntity;
import com.liubo.domain.trade.model.entity.TradeLockRuleCommandEntity;
import com.liubo.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import com.liubo.domain.trade.service.lock.filter.ActivityUsabilityRuleFilter;
import com.liubo.domain.trade.service.lock.filter.UserTakeLimitRuleFilter;
import com.liubo.types.design.framework.link.model2.LinkArmory;
import com.liubo.types.design.framework.link.model2.chain.BusinessLinkedList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/7/29 08:55
 */
@Slf4j
@Service
public class TradeLockRuleFilterFactory {


    @Bean("tradeLockRuleFilter")
    public BusinessLinkedList<TradeLockRuleCommandEntity, TradeLockRuleFilterFactory.DynamicContext, TradeLockRuleFilterBackEntity> tradeRuleFilter(
            ActivityUsabilityRuleFilter activityUsabilityRuleFilter, UserTakeLimitRuleFilter userTakeLimitRuleFilter) {

        LinkArmory<TradeLockRuleCommandEntity, DynamicContext, TradeLockRuleFilterBackEntity> tradeRuleFilter =
                new LinkArmory<>("交易规则过滤链", activityUsabilityRuleFilter, userTakeLimitRuleFilter);
        return tradeRuleFilter.getLogicLink();
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DynamicContext {
        private String teamStockKey = "group_buy_market_team_stock_key_";
        private GroupBuyActivityEntity groupBuyActivity;
        private Integer UserTakeOrderCount;

        public String generateTeamStockKey(String teamId) {
            if (StrUtil.isBlank(teamId)) return null;
            return teamStockKey + groupBuyActivity.getActivityId() + "_" + teamId;
        }

        public String generateRecoveryTeamStockKey(String teamId) {
            if (StrUtil.isBlank(teamId)) return null;
            return teamStockKey + groupBuyActivity.getActivityId() + "_" + teamId + "_recovery";
        }
    }
}
