package com.liubo.domain.activity.service.trial;

import cn.bugstack.wrench.design.framework.tree.AbstractMultiThreadStrategyRouter;
import com.liubo.domain.activity.adapter.repository.IActivityRepository;
import com.liubo.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import jakarta.annotation.Resource;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeoutException;

/**
 * @author 68
 * 2026/7/24 09:39
 */
public abstract class AbstractGroupBuyMarketSupport<MarketProductEntity, DynamicContext, TrialBalanceEntity>
        extends AbstractMultiThreadStrategyRouter<MarketProductEntity, DefaultActivityStrategyFactory.ActivityStrategyContext, TrialBalanceEntity> {

    protected long timeout = 500;

    @Resource
    protected IActivityRepository repository;

    @Resource
    protected ThreadPoolExecutor threadPoolExecutor;

    @Override
    protected void multiThread(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.ActivityStrategyContext activityStrategyContext) throws ExecutionException, InterruptedException, TimeoutException {

    }
}
