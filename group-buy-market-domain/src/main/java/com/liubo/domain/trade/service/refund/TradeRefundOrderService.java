package com.liubo.domain.trade.service.refund;

import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.entity.*;
import com.liubo.domain.trade.model.valobj.*;
import com.liubo.domain.trade.service.ITradeRefundOrderService;
import com.liubo.domain.trade.service.refund.business.IRefundOrderStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author 68
 * 2026/8/8 13:03
 */
@Service
@Slf4j
public class TradeRefundOrderService implements ITradeRefundOrderService {

    private final ITradeRepository repository;

    private final Map<String, IRefundOrderStrategy> refundOrderStrategyMap;

    public TradeRefundOrderService(ITradeRepository repository, Map<String, IRefundOrderStrategy> refundOrderStrategyMap) {
        this.repository = repository;
        this.refundOrderStrategyMap = refundOrderStrategyMap;
    }

    @Override
    public TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity commandEntity) {
        log.info("逆向流程，退单操作 userId:{} outTradeNo:{}", commandEntity.getUserId(), commandEntity.getOutTradeNo());

        // 1. 查询外部交易单，组队id、orderId、拼团状态
        MarketPayOrderEntity marketPayOrderEntity = repository.queryMarketPayOrderEntityByOutTradeNo(commandEntity.getUserId(), commandEntity.getOutTradeNo());
        TradeOrderStatusVO tradeOrderStatusVO = marketPayOrderEntity.getTradeOrderStatusVO();
        String teamId = marketPayOrderEntity.getTeamId();
        String orderId = marketPayOrderEntity.getOrderId();

        // 返回幂等，已完成退单
        if (TradeOrderStatusVO.CLOSE.equals(tradeOrderStatusVO)) {
            log.info("逆向流程，退单操作(幂等-重复退单) userId:{} outTradeNo:{}", commandEntity.getUserId(), commandEntity.getOutTradeNo());
            return TradeRefundBehaviorEntity.builder()
                    .userId(commandEntity.getUserId())
                    .orderId(orderId)
                    .teamId(teamId)
                    .tradeRefundBehaviorVO(TradeRefundBehaviorVO.REPEAT)
                    .build();
        }
        // 2. 查询拼团状态
        GroupBuyTeamEntity groupBuyTeamEntity = repository.queryGroupBuyTeamEntityByTeamId(teamId);
        GroupBuyTeamStatusVO groupBuyTeamStatusVO = groupBuyTeamEntity.getStatus();
        RefundTypeVO refundStrategy = RefundTypeVO.getRefundStrategy(groupBuyTeamStatusVO, tradeOrderStatusVO);
        IRefundOrderStrategy refundOrderStrategy = refundOrderStrategyMap.get(refundStrategy.getStrategy());
        refundOrderStrategy.refundOrder(TradeRefundOrderEntity.builder()
                .activityId(groupBuyTeamEntity.getActivityId())
                .userId(commandEntity.getUserId())
                .orderId(orderId)
                .teamId(teamId)
                .build());
        return TradeRefundBehaviorEntity.builder()
                .userId(commandEntity.getUserId())
                .orderId(orderId)
                .teamId(teamId)
                .tradeRefundBehaviorVO(TradeRefundBehaviorVO.SUCCESS)
                .build();
    }

    @Override
    public void restoreTeamLockStock(TeamRefundSuccessVO teamRefundSuccess) throws Exception{
        log.info("逆向流程，恢复锁单量 userId:{} activityId:{} teamId:{}", teamRefundSuccess.getUserId(), teamRefundSuccess.getActivityId(), teamRefundSuccess.getTeamId());
        String type = teamRefundSuccess.getType();

        // 根据枚举值获取对应的退单类型
        RefundTypeVO refundTypeVO = RefundTypeVO.getByCode(type);
        IRefundOrderStrategy refundOrderStrategy = refundOrderStrategyMap.get(refundTypeVO.getStrategy());

        // 逆向库存操作，恢复锁单量
        refundOrderStrategy.reverseStock(teamRefundSuccess);
    }
}
