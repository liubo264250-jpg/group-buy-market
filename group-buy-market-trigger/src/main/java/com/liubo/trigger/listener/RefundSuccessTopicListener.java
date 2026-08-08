package com.liubo.trigger.listener;

import com.alibaba.fastjson.JSON;
import com.liubo.domain.trade.model.valobj.TeamRefundSuccessVO;
import com.liubo.domain.trade.service.ITradeRefundOrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * @author 68
 * 2026/8/8 17:06
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "${rocketmq.topic.team_refund}",          // 替换为具体 topic
        consumerGroup = "group_buy_market_team_refund_consumer_group" // 替换为具体消费组名
)
public class RefundSuccessTopicListener implements RocketMQListener<String> {

    @Resource
    private ITradeRefundOrderService tradeRefundOrderService;

    @Override
    public void onMessage(String message) {
        log.info("接收消息（退单成功）- 恢复拼团队伍锁单量:{}", message);
        TeamRefundSuccessVO teamRefundSuccess = JSON.parseObject(message, TeamRefundSuccessVO.class);
        try {
            tradeRefundOrderService.restoreTeamLockStock(teamRefundSuccess);
        } catch (Exception e) {
            log.info("接收消息（退单成功）- 恢复拼团队伍锁单量失败:{}", message, e);
            // 抛异常，mq消息会重试
            throw new RuntimeException(e);
        }
    }
}
