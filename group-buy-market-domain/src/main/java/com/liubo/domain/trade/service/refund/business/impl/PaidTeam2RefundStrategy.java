package com.liubo.domain.trade.service.refund.business.impl;

import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.aggregate.GroupBuyRefundAggregate;
import com.liubo.domain.trade.model.entity.GroupBuyTeamEntity;
import com.liubo.domain.trade.model.entity.NotifyTaskEntity;
import com.liubo.domain.trade.model.entity.TradeRefundOrderEntity;
import com.liubo.domain.trade.model.valobj.GroupTypeVO;
import com.liubo.domain.trade.model.valobj.TeamRefundSuccessVO;
import com.liubo.domain.trade.service.refund.business.AbstractRefundOrderStrategy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/8/8 14:40
 */
@Service("paidTeam2RefundStrategy")
@Slf4j
public class PaidTeam2RefundStrategy extends AbstractRefundOrderStrategy {

    @Resource
    private ITradeRepository repository;
    @Override
    public void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) {
        log.info("退单；已支付，已成团 userId:{} teamId:{} orderId:{}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getTeamId(), tradeRefundOrderEntity.getOrderId());

        GroupBuyTeamEntity groupBuyTeamEntity = repository.queryGroupBuyTeamEntityByTeamId(tradeRefundOrderEntity.getTeamId());
        Integer completeCount = groupBuyTeamEntity.getCompleteCount();

        // 最后一笔也退单，则更新拼团订单为失败
        GroupTypeVO groupBuyOrderEnumVO = 1 == completeCount ? GroupTypeVO.FAIL : GroupTypeVO.COMPLETE_FAIL;

        // 1. 退单，已支付&已成团
        NotifyTaskEntity notifyTaskEntity = repository.paidTeam2Refund(GroupBuyRefundAggregate.buildPaidTeam2RefundAggregate(tradeRefundOrderEntity, -1, -1, groupBuyOrderEnumVO));

        // 2. 发送MQ消息
        sendRefundNotifyMessage(notifyTaskEntity, "已支付，已成团");
    }

    @Override
    public void reverseStock(TeamRefundSuccessVO teamRefundSuccessVO) throws Exception {
        log.info("退单；已支付、已成团，队伍组队结束，不需要恢复锁单量 {} {} {}", teamRefundSuccessVO.getUserId(), teamRefundSuccessVO.getActivityId(), teamRefundSuccessVO.getTeamId());
    }
}
