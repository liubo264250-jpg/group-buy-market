package com.liubo.infrastructure.adapter.repository;

import com.liubo.infrastructure.dcc.DCCService;
import com.liubo.infrastructure.redis.IRedisService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;


/**
 * @author 68
 * 2026/8/3 08:06
 */
public abstract class AbstractRepository {

    private final Logger logger = LoggerFactory.getLogger(AbstractRepository.class);

    @Resource
    protected IRedisService redisService;

    @Resource
    protected DCCService dccService;


    protected <T> T getFromCacheDB(String cacheKey, Supplier<T> dbFallback) {
        if (dccService.isCacheOpenSwitch()) {
            T value = redisService.getValue(cacheKey);
            if (null != value) {
                return value;
            }
            T dbResult = dbFallback.get();
            if (null == dbResult) {
                return null;
            }
            redisService.setValue(cacheKey, dbResult);
            return dbResult;
        } else {
            logger.warn("缓存降级 {}", cacheKey);
            return dbFallback.get();
        }
    }
}
