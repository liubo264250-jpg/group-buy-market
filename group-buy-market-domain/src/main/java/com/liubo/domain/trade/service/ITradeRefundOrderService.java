package com.liubo.domain.trade.service;

import com.liubo.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import com.liubo.domain.trade.model.valobj.TeamRefundSuccessVO;
import com.liubo.domain.trade.model.entity.TradeRefundBehaviorEntity;
import com.liubo.domain.trade.model.entity.TradeRefundCommandEntity;

import java.util.List;

/**
 * @author 68
 * 2026/8/8 13:02
 */
public interface ITradeRefundOrderService {
    TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity commandEntity)throws Exception;

    void restoreTeamLockStock(TeamRefundSuccessVO teamRefundSuccess) throws Exception;

    List<UserGroupBuyOrderDetailEntity> queryTimeoutUnpaidOrderList();
}
