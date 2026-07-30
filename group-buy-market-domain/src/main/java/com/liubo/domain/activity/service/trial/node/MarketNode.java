package com.liubo.domain.activity.service.trial.node;

import com.alibaba.fastjson.JSON;
import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.SCSkuActivityEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.SkuVO;
import com.liubo.domain.activity.service.trial.AbstractGroupBuyMarketSupport;
import com.liubo.domain.activity.service.trial.discount.IDiscountCalculateService;
import com.liubo.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import com.liubo.types.design.framework.tree.StrategyHandler;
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
public class MarketNode extends AbstractGroupBuyMarketSupport<MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, TrialBalanceEntity> {

    @Resource
    private TagNode tagNode;

    @Resource
    private ErrorNode errorNode;

    @Resource
    private Map<String, IDiscountCalculateService> discountCalculateServiceMap;

    @Override
    protected void multiThread(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws ExecutionException, InterruptedException, TimeoutException {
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
        dynamicContext.setGroupBuyActivityDisCountVO(activityFuture.join());
        dynamicContext.setSkuVO(skuFuture.get());

        log.info("拼团商品查询试算服务-MarketNode userId:{} 异步线程加载数据完成", requestParameter.getUserId());
    }

    @Override
    protected TrialBalanceEntity doApply(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        log.info("拼团商品查询试算服务-MarketNode userId:{} requestParameter:{}", requestParameter.getUserId(), JSON.toJSONString(requestParameter));
        GroupBuyActivityDisCountVO groupBuyActivityDiscountVO = dynamicContext.getGroupBuyActivityDisCountVO();
        if (null == groupBuyActivityDiscountVO) {
            return route(requestParameter, dynamicContext);
        }
        GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount = groupBuyActivityDiscountVO.getGroupBuyDiscount();
        SkuVO skuVO = dynamicContext.getSkuVO();
        if (null == groupBuyDiscount || null == skuVO) {
            return route(requestParameter, dynamicContext);
        }
        IDiscountCalculateService discountCalculateService = discountCalculateServiceMap.get(groupBuyDiscount.getMarketPlan().getCode());
        if (null == discountCalculateService) {
            log.info("不存在{}类型的折扣计算服务，支持类型为:{}", groupBuyDiscount.getMarketPlan(), JSON.toJSONString(discountCalculateServiceMap.keySet()));
            throw new AppException(ResponseCode.E0001.getCode(), ResponseCode.E0001.getInfo());
        }
        // 折扣价格
        BigDecimal payPrice = discountCalculateService.calculateDiscount(requestParameter.getUserId(), skuVO.getOriginalPrice(), groupBuyDiscount);
        dynamicContext.setDeductionPrice(skuVO.getOriginalPrice().subtract(payPrice));
        dynamicContext.setPayPrice(payPrice);
        return route(requestParameter, dynamicContext);
    }

    @Override
    public StrategyHandler<MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, TrialBalanceEntity> get(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        if (null == dynamicContext.getGroupBuyActivityDisCountVO() || null == dynamicContext.getSkuVO()) {
            return errorNode;
        }
        return tagNode;
    }
}
