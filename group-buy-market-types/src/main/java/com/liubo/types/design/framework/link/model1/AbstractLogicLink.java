package com.liubo.types.design.framework.link.model1;

/**
 * @author 68
 * 2026/7/28 08:34
 */
public abstract class AbstractLogicLink<T, D, R> implements ILogicLink<T, D, R> {
    private ILogicLink<T, D, R> next;

    @Override
    public ILogicLink<T, D, R> next() {
        return next;
    }

    @Override
    public ILogicLink<T, D, R> appendNext(ILogicLink<T, D, R> next) {
        this.next = next;
        return next;
    }

    protected R next(T requestParameter, D dynamicContext) throws Exception {
        return next.apply(requestParameter, dynamicContext);
    }
}
