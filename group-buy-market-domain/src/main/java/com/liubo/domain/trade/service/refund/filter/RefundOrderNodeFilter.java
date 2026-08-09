package com.liubo.domain.trade.service.refund.filter;

import cn.bugstack.wrench.design.framework.link.model2.handler.ILogicHandler;
import com.liubo.domain.trade.model.entity.*;
import com.liubo.domain.trade.model.valobj.GroupBuyTeamStatusVO;
import com.liubo.domain.trade.model.valobj.RefundTypeVO;
import com.liubo.domain.trade.model.valobj.TradeOrderStatusVO;
import com.liubo.domain.trade.model.valobj.TradeRefundBehaviorVO;
import com.liubo.domain.trade.service.refund.business.IRefundOrderStrategy;
import com.liubo.domain.trade.service.refund.factory.TradeRefundOrderRuleFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author 68
 * 2026/8/8 22:29
 */
@Slf4j
@Service
public class RefundOrderNodeFilter implements ILogicHandler<TradeRefundCommandEntity,
        TradeRefundOrderRuleFactory.TradeRefundOrderContext, TradeRefundBehaviorEntity> {

    @Resource
    private Map<String, IRefundOrderStrategy> refundOrderStrategyMap;

    @Override
    public TradeRefundBehaviorEntity apply(TradeRefundCommandEntity commandEntity, TradeRefundOrderRuleFactory.TradeRefundOrderContext dynamicContext) throws Exception {
        log.info("逆向流程-退单操作，退单策略处理 userId:{} outTradeNo:{}", commandEntity.getUserId(), commandEntity.getOutTradeNo());

        // 上下文数据
        MarketPayOrderEntity marketPayOrderEntity = dynamicContext.getMarketPayOrderEntity();
        TradeOrderStatusVO tradeOrderStatusEnumVO = marketPayOrderEntity.getTradeOrderStatusVO();

        GroupBuyTeamEntity groupBuyTeamEntity = dynamicContext.getGroupBuyTeamEntity();
        GroupBuyTeamStatusVO groupBuyOrderVO = groupBuyTeamEntity.getStatus();

        // 获取执行策略
        RefundTypeVO refundType = RefundTypeVO.getRefundStrategy(groupBuyOrderVO, tradeOrderStatusEnumVO);
        IRefundOrderStrategy refundOrderStrategy = refundOrderStrategyMap.get(refundType.getStrategy());

        // 执行退单操作
        refundOrderStrategy.refundOrder(TradeRefundOrderEntity.builder()
                .userId(commandEntity.getUserId())
                .orderId(marketPayOrderEntity.getOrderId())
                .teamId(marketPayOrderEntity.getTeamId())
                .outTradeNo(commandEntity.getOutTradeNo())
                .activityId(groupBuyTeamEntity.getActivityId())
                .build());
        return stop(commandEntity,dynamicContext,TradeRefundBehaviorEntity.builder()
                .userId(commandEntity.getUserId())
                .orderId(marketPayOrderEntity.getOrderId())
                .teamId(marketPayOrderEntity.getTeamId())
                .tradeRefundBehaviorVO(TradeRefundBehaviorVO.SUCCESS)
                .build());
    }
}
