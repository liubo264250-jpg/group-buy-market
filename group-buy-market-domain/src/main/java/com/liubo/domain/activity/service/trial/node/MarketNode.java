package com.liubo.domain.activity.service.trial.node;

import cn.bugstack.wrench.design.framework.tree.StrategyHandler;
import com.alibaba.fastjson.JSON;
import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.SCSkuActivityEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.SkuVO;
import com.liubo.domain.activity.service.trial.AbstractGroupBuyMarketSupport;
import com.liubo.domain.activity.service.trial.discount.IDiscountCalculateService;
import com.liubo.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import com.liubo.types.enums.ResponseCode;
import com.liubo.types.exception.AppException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @author 68
 * 2026/7/25 00:02
 */
@Slf4j
@Service
public class MarketNode extends AbstractGroupBuyMarketSupport<MarketProductEntity, DefaultActivityStrategyFactory.ActivityStrategyContext, TrialBalanceEntity> {

    @Resource
    private TagNode tagNode;

    @Resource
    private ErrorNode errorNode;

    @Resource
    private Map<String, IDiscountCalculateService> discountCalculateServiceMap;

    @Override
    protected void multiThread(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.ActivityStrategyContext activityStrategyContext) throws ExecutionException, InterruptedException, TimeoutException {
        // 查SC商品活动配置
        CompletableFuture<SCSkuActivityEntity> scSkuActivityFuture = CompletableFuture.supplyAsync(
                () -> repository.querySCSkuActivityEntityBySCGoodsId(
                        requestParameter.getSource(),
                        requestParameter.getChannel(),
                        requestParameter.getGoodsId(),
                        requestParameter.getActivityId()),
                threadPoolExecutor
        );
        CompletableFuture<SkuVO> skuFuture = CompletableFuture.supplyAsync(
                () -> repository.querySkuByGoodsId(requestParameter.getGoodsId()),
                threadPoolExecutor
        );
        Long activityId = requestParameter.getActivityId();
        CompletableFuture<GroupBuyActivityDisCountVO> activityFuture;
        if (activityId != null) {
            // activityId 已知，直接查，不依赖 scSkuActivityFuture
            activityFuture = CompletableFuture.supplyAsync(() -> repository.queryGroupBuyActivityDiscountVO(activityId), threadPoolExecutor);
        } else {
            // activityId 未知，依赖 scSkuActivityFuture 的结果
            activityFuture = scSkuActivityFuture.thenApplyAsync(
                    scSkuActivity -> {
                        if (scSkuActivity == null) return null;
                        return repository.queryGroupBuyActivityDiscountVO(scSkuActivity.getActivityId());}, threadPoolExecutor
            );
        }

        CompletableFuture.allOf(activityFuture, skuFuture).get(timeout, TimeUnit.MINUTES);
        activityStrategyContext.setGroupBuyActivityDisCountVO(activityFuture.join());
        activityStrategyContext.setSkuVO(skuFuture.get());

        log.info("拼团商品查询试算服务-MarketNode userId:{} 异步线程加载数据完成", requestParameter.getUserId());
    }

    @Override
    protected TrialBalanceEntity doApply(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.ActivityStrategyContext activityStrategyContext) throws Exception {
        log.info("拼团商品查询试算服务-MarketNode userId:{} requestParameter:{}", requestParameter.getUserId(), JSON.toJSONString(requestParameter));
        GroupBuyActivityDisCountVO groupBuyActivityDiscountVO = activityStrategyContext.getGroupBuyActivityDisCountVO();
        if (null == groupBuyActivityDiscountVO) {
            return router(requestParameter, activityStrategyContext);
        }
        GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount = groupBuyActivityDiscountVO.getGroupBuyDiscount();
        SkuVO skuVO = activityStrategyContext.getSkuVO();
        if (null == groupBuyDiscount || null == skuVO) {
            return router(requestParameter, activityStrategyContext);
        }
        IDiscountCalculateService discountCalculateService = discountCalculateServiceMap.get(groupBuyDiscount.getMarketPlan().getCode());
        if (null == discountCalculateService) {
            log.info("不存在{}类型的折扣计算服务，支持类型为:{}", groupBuyDiscount.getMarketPlan(), JSON.toJSONString(discountCalculateServiceMap.keySet()));
            throw new AppException(ResponseCode.E0001.getCode(), ResponseCode.E0001.getInfo());
        }
        // 折扣价格
        BigDecimal payPrice = discountCalculateService.calculateDiscount(requestParameter.getUserId(), skuVO.getOriginalPrice(), groupBuyDiscount);
        activityStrategyContext.setDeductionPrice(skuVO.getOriginalPrice().subtract(payPrice));
        activityStrategyContext.setPayPrice(payPrice);
        return router(requestParameter, activityStrategyContext);
    }

    @Override
    public StrategyHandler<MarketProductEntity, DefaultActivityStrategyFactory.ActivityStrategyContext, TrialBalanceEntity> get(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.ActivityStrategyContext activityStrategyContext) throws Exception {
        if (null == activityStrategyContext.getGroupBuyActivityDisCountVO() || null == activityStrategyContext.getSkuVO()) {
            return errorNode;
        }
        return tagNode;
    }
}
