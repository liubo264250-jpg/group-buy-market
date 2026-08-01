package com.liubo.test;

import com.liubo.infrastructure.event.EventPublisher;
import com.liubo.types.utils.DateUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class ApiTest {

    @Resource
    private EventPublisher publisher;

    @Value("${rocketmq.topic.team_success}")
    private String routingKey;

    @Test
    public void test() throws InterruptedException {
//        CountDownLatch countDownLatch = new CountDownLatch(1);
//
//        publisher.publish(routingKey, "订单结算：ORD-20231234");
//        publisher.publish(routingKey, "订单结算：ORD-20231235");
//        publisher.publish(routingKey, "订单结算：ORD-20231236");
//        publisher.publish(routingKey, "订单结算：ORD-20231237");
//        publisher.publish(routingKey, "订单结算：ORD-20231238");
//
//        // 等待，消息消费。测试后，可主动关闭。
//        countDownLatch.await();
        Date validStartTime = DateUtils.now();
        System.out.println(DateUtils.format(validStartTime));
    }
}
