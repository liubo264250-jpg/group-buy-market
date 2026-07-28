package com.liubo.types.design.framework.link.model2.handler;

/**
 * @author 68
 * 2026/7/28 08:48
 */
public interface ILogicHandler<T, D, R> {
    default R next(T requestParameter, D dynamicContext) {
        return null;
    }

    R apply(T requestParameter, D dynamicContext) throws Exception;
}
