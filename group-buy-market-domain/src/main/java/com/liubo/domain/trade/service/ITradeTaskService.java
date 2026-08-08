package com.liubo.domain.trade.service;

import com.liubo.domain.trade.model.entity.NotifyTaskEntity;

import java.util.Map;

/**
 * @author 68
 * 2026/8/8 16:16
 */
public interface ITradeTaskService {

    Map<String, Integer> execNotifyJob() throws Exception;

    Map<String, Integer> execNotifyJob(String teamId) throws Exception;

    Map<String, Integer> execNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception;
}
