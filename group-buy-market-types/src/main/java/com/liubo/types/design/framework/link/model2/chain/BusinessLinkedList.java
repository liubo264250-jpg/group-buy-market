package com.liubo.types.design.framework.link.model2.chain;

import com.liubo.types.design.framework.link.model2.handler.ILogicHandler;

/**
 * @author 68
 * 2026/7/28 08:48
 */
public class BusinessLinkedList<T, D, R> extends LinkedList<ILogicHandler<T, D, R>> implements ILogicHandler<T, D, R> {

    public BusinessLinkedList(String name) {
        super(name);
    }

    @Override
    public R apply(T requestParameter, D dynamicContext) throws Exception {
        Node<ILogicHandler<T, D, R>> current = first;
        do {
            ILogicHandler<T, D, R> item = current.item;
            R apply = item.apply(requestParameter, dynamicContext);
            if (null != apply) {
                return apply;
            }
            current = current.next;
        } while (null != current);
        return null;
    }
}
