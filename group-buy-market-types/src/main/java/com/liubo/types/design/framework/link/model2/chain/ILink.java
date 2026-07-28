package com.liubo.types.design.framework.link.model2.chain;

/**
 * @author 68
 * 2026/7/28 08:39
 */
public interface ILink<E> {
    boolean add(E e);

    boolean addFirst(E e);

    boolean addLast(E e);

    boolean remove(Object o);

    E get(int index);

    void printLinkList();
}
