package com.liubo.trigger.listener;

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
    @Override
    public void onMessage(String message) {
        log.info("接收消息（退单成功）:{}", message);
    }
}
