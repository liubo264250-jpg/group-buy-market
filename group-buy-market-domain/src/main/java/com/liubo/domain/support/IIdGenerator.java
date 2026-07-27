package com.liubo.domain.support;

import com.liubo.types.common.Constants;

/**
 * @author 68
 * 2026/7/27 08:16
 */
public interface IIdGenerator {
    /**
     * 策略类型
     *
     * @return ID 生成器类型
     */
    Constants.Ids getType();

    /**
     * 获取ID，目前有两种实现方式
     * 1. 雪花算法，用于生成单号
     * 2. 日期算法，用于生成活动编号类，特性是生成数字串较短，但指定时间内不能生成太多
     * 3. 随机算法，用于生成策略ID
     *
     * @return ID
     */
    long nextId();
}
