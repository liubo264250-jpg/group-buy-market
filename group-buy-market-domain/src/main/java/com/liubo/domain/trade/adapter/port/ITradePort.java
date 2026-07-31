package com.liubo.domain.trade.adapter.port;

import com.liubo.domain.trade.model.entity.NotifyTaskEntity;

/**
 * @author 68
 * 2026/7/31 19:12
 */
public interface ITradePort {
    String groupBuyNotify(NotifyTaskEntity notifyTask) throws Exception;
}
