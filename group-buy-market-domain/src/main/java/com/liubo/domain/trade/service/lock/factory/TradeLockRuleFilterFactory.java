package com.liubo.domain.trade.service.lock.factory;

import cn.bugstack.wrench.design.framework.link.model2.DynamicContext;
import cn.bugstack.wrench.design.framework.link.model2.LinkArmory;
import cn.bugstack.wrench.design.framework.link.model2.chain.BusinessLinkedList;
import cn.hutool.core.util.StrUtil;
import com.liubo.domain.trade.model.entity.GroupBuyActivityEntity;
import com.liubo.domain.trade.model.entity.TradeLockRuleCommandEntity;
import com.liubo.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import com.liubo.domain.trade.service.lock.filter.ActivityUsabilityRuleFilter;
import com.liubo.domain.trade.service.lock.filter.TeamStockOccupyRuleFilter;
import com.liubo.domain.trade.service.lock.filter.UserTakeLimitRuleFilter;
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

    public static final String teamStockKey = "group_buy_market_team_stock_key_";


    @Bean("tradeLockRuleFilter")
    public BusinessLinkedList<TradeLockRuleCommandEntity, TradeLockContext, TradeLockRuleFilterBackEntity> tradeRuleFilter(
            ActivityUsabilityRuleFilter activityUsabilityRuleFilter,
            UserTakeLimitRuleFilter userTakeLimitRuleFilter,
            TeamStockOccupyRuleFilter teamStockOccupyRuleFilter) {

        LinkArmory<TradeLockRuleCommandEntity, TradeLockContext, TradeLockRuleFilterBackEntity> tradeRuleFilter =
                new LinkArmory<>("交易规则过滤链", activityUsabilityRuleFilter, userTakeLimitRuleFilter,teamStockOccupyRuleFilter);
        return tradeRuleFilter.getLogicLink();
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TradeLockContext extends DynamicContext {
        private GroupBuyActivityEntity groupBuyActivity;
        private Integer UserTakeOrderCount;

        public String generateTeamStockKey(String teamId) {
            if (StrUtil.isBlank(teamId)) return null;
            return TradeLockRuleFilterFactory.generateTeamStockKey(groupBuyActivity.getActivityId(), teamId);
        }

        public String generateRecoveryTeamStockKey(String teamId) {
            if (StrUtil.isBlank(teamId)) return null;
            return TradeLockRuleFilterFactory.generateRecoveryTeamStockKey(groupBuyActivity.getActivityId(), teamId);
        }
    }

    public static String generateTeamStockKey(Long activityId, String teamId) {
        return teamStockKey + activityId + "_" + teamId;
    }

    public static String generateRecoveryTeamStockKey(Long activityId, String teamId) {
        return teamStockKey + activityId + "_" + teamId + "_recovery";
    }
}
