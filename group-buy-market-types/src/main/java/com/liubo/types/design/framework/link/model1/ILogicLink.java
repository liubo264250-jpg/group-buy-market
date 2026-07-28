package com.liubo.types.design.framework.link.model1;

/**
 * @author 68
 * 2026/7/28 08:32
 */
public interface ILogicLink<T, D, R> extends ILogicChainArmory<T, D, R> {
    R apply(T requestParameter, D dynamicContext) throws Exception;
}
