package com.liubo.types.design.framework.link.model2;

import com.liubo.types.design.framework.link.model2.chain.BusinessLinkedList;
import com.liubo.types.design.framework.link.model2.handler.ILogicHandler;

/**
 * @author 68
 * 2026/7/28 08:48
 */
public class LinkArmory<T, D, R> {
    private final BusinessLinkedList<T, D, R> logicLink;

    @SafeVarargs
    public LinkArmory(String linkName, ILogicHandler<T, D, R>... logicHandlers) {
        logicLink = new BusinessLinkedList<>(linkName);
        for (ILogicHandler<T, D, R> logicHandler: logicHandlers){
            logicLink.add(logicHandler);
        }
    }

    public BusinessLinkedList<T, D, R> getLogicLink() {
        return logicLink;
    }
}
