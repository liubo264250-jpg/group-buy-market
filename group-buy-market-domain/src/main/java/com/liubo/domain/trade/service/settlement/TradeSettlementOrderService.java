package com.liubo.domain.trade.service.settlement;

import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.aggregate.GroupBuyTeamSettlementAggregate;
import com.liubo.domain.trade.model.entity.*;
import com.liubo.domain.trade.service.ITradeSettlementOrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/7/30 09:02
 */
@Slf4j
@Service
public class TradeSettlementOrderService implements ITradeSettlementOrderService {

    @Resource
    private ITradeRepository tradeRepository;

    @Override
    public TradePaySettlementEntity settlementMarketPayOrder(TradePaySuccessEntity tradePaySuccessEntity) {
        log.info("拼团交易-支付订单结算:{} outTradeNo:{}", tradePaySuccessEntity.getUserId(), tradePaySuccessEntity.getOutTradeNo());
        String userId = tradePaySuccessEntity.getUserId();
        String outTradeNo = tradePaySuccessEntity.getOutTradeNo();
        String channel = tradePaySuccessEntity.getChannel();
        String source = tradePaySuccessEntity.getSource();
        // 查询拼团信息
        MarketPayOrderEntity marketPayOrderEntity = tradeRepository.queryMarketPayOrderByOutTradeNo(userId, outTradeNo);
        // 查询组团信息
        GroupBuyTeamEntity groupBuyTeamEntity = tradeRepository.queryGroupBuyTeamByTeamId(marketPayOrderEntity.getTeamId());
        // 拼团交易结算
        GroupBuyTeamSettlementAggregate groupBuyTeamSettlementAggregate = GroupBuyTeamSettlementAggregate.builder()
                .userEntity(UserEntity.builder().userId(userId).build())
                .groupBuyTeamEntity(groupBuyTeamEntity)
                .tradePaySuccessEntity(tradePaySuccessEntity)
                .build();
        tradeRepository.settlementMarketPayOrder(groupBuyTeamSettlementAggregate);
        // 返回结算信息
        return TradePaySettlementEntity.builder()
                .source(source)
                .channel(channel)
                .userId(userId)
                .teamId(marketPayOrderEntity.getTeamId())
                .activityId(groupBuyTeamEntity.getActivityId())
                .outTradeNo(outTradeNo)
                .build();
    }
}
