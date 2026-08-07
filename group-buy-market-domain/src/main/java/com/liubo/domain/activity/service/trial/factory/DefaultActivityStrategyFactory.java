package com.liubo.domain.activity.service.trial.factory;

import cn.bugstack.wrench.design.framework.tree.DynamicContext;
import cn.bugstack.wrench.design.framework.tree.StrategyHandler;
import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.SkuVO;
import com.liubo.domain.activity.service.trial.node.RootNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author 68
 * 2026/7/24 09:38
 */
@Service
public class DefaultActivityStrategyFactory {
    private final RootNode rootNode;

    public DefaultActivityStrategyFactory(RootNode rootNode) {
        this.rootNode = rootNode;
    }

    public StrategyHandler<MarketProductEntity, ActivityStrategyContext, TrialBalanceEntity> strategyHandler() {
        return rootNode;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ActivityStrategyContext extends DynamicContext {
        private GroupBuyActivityDisCountVO groupBuyActivityDisCountVO;
        private SkuVO skuVO;
        private BigDecimal deductionPrice;
        private BigDecimal payPrice;
        boolean enable;
        boolean visible;
    }
}

