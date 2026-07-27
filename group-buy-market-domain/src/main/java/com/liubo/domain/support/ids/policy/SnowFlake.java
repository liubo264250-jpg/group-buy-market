package com.liubo.domain.support.ids.policy;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.IdUtil;
import com.liubo.domain.support.IIdGenerator;
import com.liubo.types.common.Constants;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * @author 68
 * 2026/7/18 10:34
 */
@Component
public class SnowFlake implements IIdGenerator {
    private Snowflake snowflake;

    @PostConstruct
    public void init() {
        // 0 ~ 31 位，可以采用配置的方式使用
        long workerId;
        try {
            workerId = NetUtil.ipv4ToLong(NetUtil.getLocalhostStr());
        } catch (Exception e) {
            workerId = NetUtil.getLocalhostStr().hashCode();
        }

        workerId = workerId >> 16 & 31;

        long dataCenterId = 1L;
        snowflake = IdUtil.getSnowflake(workerId, dataCenterId);
    }

    @Override
    public Constants.Ids getType() {
        return Constants.Ids.SnowFlake;
    }

    @Override
    public long nextId() {
        return snowflake.nextId();
    }
}
