package com.liubo.domain.activity.service.trial.node;

import cn.bugstack.wrench.design.framework.tree.StrategyHandler;
import cn.hutool.core.util.StrUtil;
import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.service.trial.AbstractGroupBuyMarketSupport;
import com.liubo.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/7/25 16:49
 */
@Slf4j
@Service
public class TagNode extends AbstractGroupBuyMarketSupport<MarketProductEntity, DefaultActivityStrategyFactory.ActivityStrategyContext, TrialBalanceEntity> {
    @Resource
    private EndNode endNode;

    @Override
    protected TrialBalanceEntity doApply(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.ActivityStrategyContext activityStrategyContext) throws Exception {
        // 获取拼团活动配置
        GroupBuyActivityDisCountVO groupBuyActivityDiscountVO = activityStrategyContext.getGroupBuyActivityDisCountVO();

        String tagId = groupBuyActivityDiscountVO.getTagId();
        String userId = requestParameter.getUserId();
        boolean visible = groupBuyActivityDiscountVO.isVisible();
        boolean enable = groupBuyActivityDiscountVO.isEnable();
        if (StrUtil.isBlank(tagId)) {
            activityStrategyContext.setVisible(true);
            activityStrategyContext.setEnable(true);
            return router(requestParameter, activityStrategyContext);
        }
        // 是否在人群范围内
        boolean isWithin = repository.isTagCrowdRange(tagId,userId);
        activityStrategyContext.setVisible(visible || isWithin);
        activityStrategyContext.setEnable(enable || isWithin);
        return router(requestParameter, activityStrategyContext);
    }

    @Override
    public StrategyHandler<MarketProductEntity, DefaultActivityStrategyFactory.ActivityStrategyContext, TrialBalanceEntity> get(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.ActivityStrategyContext activityStrategyContext) throws Exception {
        return endNode;
    }
}
