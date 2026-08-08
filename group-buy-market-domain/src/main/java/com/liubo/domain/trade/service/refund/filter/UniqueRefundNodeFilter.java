package com.liubo.domain.trade.service.refund.filter;

import cn.bugstack.wrench.design.framework.link.model2.handler.ILogicHandler;
import com.liubo.domain.trade.model.entity.MarketPayOrderEntity;
import com.liubo.domain.trade.model.entity.TradeRefundBehaviorEntity;
import com.liubo.domain.trade.model.entity.TradeRefundCommandEntity;
import com.liubo.domain.trade.model.valobj.TradeOrderStatusVO;
import com.liubo.domain.trade.model.valobj.TradeRefundBehaviorVO;
import com.liubo.domain.trade.service.refund.factory.TradeRefundOrderRuleFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/8/8 22:29
 */
@Slf4j
@Service
public class UniqueRefundNodeFilter implements ILogicHandler<TradeRefundCommandEntity,
        TradeRefundOrderRuleFactory.TradeRefundOrderContext, TradeRefundBehaviorEntity> {
    @Override
    public TradeRefundBehaviorEntity apply(TradeRefundCommandEntity commandEntity, TradeRefundOrderRuleFactory.TradeRefundOrderContext dynamicContext) throws Exception {
        log.info("逆向流程-退单操作，重复退单检查 userId:{} outTradeNo:{}", commandEntity.getUserId(), commandEntity.getOutTradeNo());

        MarketPayOrderEntity marketPayOrderEntity = dynamicContext.getMarketPayOrderEntity();
        TradeOrderStatusVO tradeOrderStatusEnumVO = marketPayOrderEntity.getTradeOrderStatusVO();

        // 返回幂等，已完成退单
        if (TradeOrderStatusVO.CLOSE.equals(tradeOrderStatusEnumVO)) {
            log.info("逆向流程，退单操作(幂等-重复退单) userId:{} outTradeNo:{}", commandEntity.getUserId(), commandEntity.getOutTradeNo());
            return TradeRefundBehaviorEntity.builder()
                    .userId(commandEntity.getUserId())
                    .orderId(marketPayOrderEntity.getOrderId())
                    .teamId(marketPayOrderEntity.getTeamId())
                    .tradeRefundBehaviorVO(TradeRefundBehaviorVO.REPEAT)
                    .build();
        }
        return next(commandEntity, dynamicContext);
    }
}
