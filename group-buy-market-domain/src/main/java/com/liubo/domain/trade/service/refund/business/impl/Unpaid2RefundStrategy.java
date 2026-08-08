package com.liubo.domain.trade.service.refund.business.impl;

import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.aggregate.GroupBuyRefundAggregate;
import com.liubo.domain.trade.model.valobj.TeamRefundSuccessVO;
import com.liubo.domain.trade.model.entity.TradeRefundOrderEntity;
import com.liubo.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import com.liubo.domain.trade.service.refund.business.IRefundOrderStrategy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/8/8 13:15
 */
@Service("unpaid2RefundStrategy")
@Slf4j
public class Unpaid2RefundStrategy implements IRefundOrderStrategy {
    @Resource
    private ITradeRepository repository;

    @Override
    public void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) {
        log.info("退单；未支付，未成团 userId:{} teamId:{} orderId:{}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getTeamId(), tradeRefundOrderEntity.getOrderId());
        repository.unpaid2Refund(GroupBuyRefundAggregate.buildUnpaid2RefundAggregate(tradeRefundOrderEntity, -1));
    }

    @Override
    public void reverseStock(TeamRefundSuccessVO teamRefundSuccessVO) throws Exception {
        log.info("退单；恢复锁单量 - 未支付，未成团，但有锁单记录，要恢复锁单库存 {} {} {}", teamRefundSuccessVO.getUserId(), teamRefundSuccessVO.getActivityId(), teamRefundSuccessVO.getTeamId());
        // 1. 恢复库存key
        String recoveryTeamStockKey = TradeLockRuleFilterFactory.generateRecoveryTeamStockKey(teamRefundSuccessVO.getActivityId(), teamRefundSuccessVO.getTeamId());
        // 2. 退单恢复「未支付，未成团，但有锁单记录，要恢复锁单库存」
        repository.refund2AddRecovery(recoveryTeamStockKey, teamRefundSuccessVO.getOrderId());
    }
}
