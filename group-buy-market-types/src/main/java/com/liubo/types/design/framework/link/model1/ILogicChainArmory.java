package com.liubo.types.design.framework.link.model1;

/**
 * @author 68
 * 2026/7/28 08:32
 */
public interface ILogicChainArmory<T, D, R> {
    ILogicLink<T, D, R> next();

    ILogicLink<T, D, R> appendNext(ILogicLink<T, D, R> next);
}
