package com.liubo.domain.trade.service.refund.business.impl;

import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.aggregate.GroupBuyRefundAggregate;
import com.liubo.domain.trade.model.entity.NotifyTaskEntity;
import com.liubo.domain.trade.model.entity.TradeRefundOrderEntity;
import com.liubo.domain.trade.model.valobj.TeamRefundSuccessVO;
import com.liubo.domain.trade.service.refund.business.AbstractRefundOrderStrategy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/8/8 14:40
 */
@Service("paid2RefundStrategy")
@Slf4j
public class Paid2RefundStrategy extends AbstractRefundOrderStrategy {

    @Resource
    private ITradeRepository repository;

    @Override
    public void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) {
        log.info("退单；已支付，未成团 userId:{} teamId:{} orderId:{}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getTeamId(), tradeRefundOrderEntity.getOrderId());

        // 1. 退单，已支付&未成团
        NotifyTaskEntity notifyTaskEntity = repository.paid2Refund(GroupBuyRefundAggregate.buildPaid2RefundAggregate(tradeRefundOrderEntity, -1, -1));
        // 2. 发送MQ消息 - 发送MQ，恢复锁单库存量使用
        sendRefundNotifyMessage(notifyTaskEntity, "已支付&未成团");
    }

    @Override
    public void reverseStock(TeamRefundSuccessVO teamRefundSuccessVO) throws Exception {
        doReverseStock(teamRefundSuccessVO, "已支付&未成团");
    }
}
