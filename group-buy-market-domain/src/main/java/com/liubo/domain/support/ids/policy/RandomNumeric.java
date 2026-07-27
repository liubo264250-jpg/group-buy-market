package com.liubo.domain.support.ids.policy;

import com.liubo.domain.support.IIdGenerator;
import com.liubo.types.common.Constants;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Component;

/**
 * @author 68
 * 2026/7/18 10:35
 */
@Component
public class RandomNumeric implements IIdGenerator {
    @Override
    public Constants.Ids getType() {
        return Constants.Ids.RandomNumeric;
    }

    @Override
    public long nextId() {
        return Long.parseLong(RandomStringUtils.randomNumeric(11));
    }
}
