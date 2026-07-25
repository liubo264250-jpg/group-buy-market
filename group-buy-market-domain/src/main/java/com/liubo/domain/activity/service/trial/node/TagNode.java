package com.liubo.domain.activity.service.trial.node;

import cn.hutool.core.util.StrUtil;
import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.service.trial.AbstractGroupBuyMarketSupport;
import com.liubo.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import com.liubo.types.design.framework.tree.StrategyHandler;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/7/25 16:49
 */
@Slf4j
@Service
public class TagNode extends AbstractGroupBuyMarketSupport<MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, TrialBalanceEntity> {
    @Resource
    private EndNode endNode;

    @Override
    protected TrialBalanceEntity doApply(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        // 获取拼团活动配置
        GroupBuyActivityDisCountVO groupBuyActivityDiscountVO = dynamicContext.getGroupBuyActivityDisCountVO();

        String tagId = groupBuyActivityDiscountVO.getTagId();
        String userId = requestParameter.getUserId();
        boolean visible = groupBuyActivityDiscountVO.isVisible();
        boolean enable = groupBuyActivityDiscountVO.isEnable();
        if (StrUtil.isBlank(tagId)) {
            dynamicContext.setVisible(true);
            dynamicContext.setEnable(true);
            return route(requestParameter, dynamicContext);
        }
        // 是否在人群范围内
        boolean isWithin = repository.isTagCrowdRange(tagId,userId);
        dynamicContext.setVisible(visible || isWithin);
        dynamicContext.setEnable(enable || isWithin);
        return route(requestParameter, dynamicContext);
    }

    @Override
    public StrategyHandler<MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, TrialBalanceEntity> get(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        return endNode;
    }
}
