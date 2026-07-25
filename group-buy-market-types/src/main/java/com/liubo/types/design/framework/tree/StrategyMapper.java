package com.liubo.types.design.framework.tree;

/**
 * @author 68
 * 2026/7/24 09:19
 */
public interface StrategyMapper<T, D, R> {

    StrategyHandler<T, D, R> get(T requestParameter, D dynamicContext) throws Exception;
}
