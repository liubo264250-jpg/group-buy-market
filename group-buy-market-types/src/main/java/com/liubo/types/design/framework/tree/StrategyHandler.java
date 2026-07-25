package com.liubo.types.design.framework.tree;

/**
 * @author 68
 * 2026/7/24 09:19
 */
public interface StrategyHandler<T, D, R> {

    @SuppressWarnings("rawtypes")
    StrategyHandler DEFAULT = (T, D) -> null;

    R apply(T requestParameter, D dynamicContext) throws Exception;
}
