package com.liubo.infrastructure.adapter.port;

import cn.hutool.core.util.StrUtil;
import com.liubo.domain.trade.adapter.port.ITradePort;
import com.liubo.domain.trade.model.entity.NotifyTaskEntity;
import com.liubo.domain.trade.model.valobj.NotifyTaskHTTPVO;
import com.liubo.domain.trade.model.valobj.NotifyTypeVO;
import com.liubo.infrastructure.event.EventPublisher;
import com.liubo.infrastructure.gateway.GroupBuyNotifyService;
import com.liubo.infrastructure.redis.IRedisService;
import jakarta.annotation.Resource;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author 68
 * 2026/7/31 19:24
 */
@Service
public class TradePort implements ITradePort {

    @Resource
    private GroupBuyNotifyService groupBuyNotifyService;

    @Resource
    private IRedisService redisService;

    @Resource
    private EventPublisher eventPublisher;

    @Override
    public String groupBuyNotify(NotifyTaskEntity notifyTask) throws Exception {
        RLock lock = redisService.getLock(notifyTask.lockKey());
        try {
            // group-buy-market 拼团服务端会被部署到多台应用服务器上，那么就会有很多任务一起执行。这个时候要进行抢占，避免被多次执行
            if (lock.tryLock(3, 0, TimeUnit.SECONDS)) {
                try {
                    if (NotifyTypeVO.HTTP.getCode().equals(notifyTask.getNotifyType())) {
                        // 无效的 notifyUrl 则直接返回成功
                        if (StrUtil.isBlank(notifyTask.getNotifyUrl())) {
                            return NotifyTaskHTTPVO.SUCCESS.getCode();
                        }
                        return groupBuyNotifyService.groupBuyNotify(notifyTask.getNotifyUrl(), notifyTask.getParameterJson());
                    }
                    if (NotifyTypeVO.MQ.getCode().equals(notifyTask.getNotifyType())) {
                        eventPublisher.publish(notifyTask.getNotifyMQ(), notifyTask.getParameterJson());
                        return NotifyTaskHTTPVO.SUCCESS.getCode();
                    }
                } finally {
                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
            return NotifyTaskHTTPVO.NULL.getCode();
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            return NotifyTaskHTTPVO.NULL.getCode();
        }
    }
}
