package com.liubo.domain.trade.service.refund.business;

import com.liubo.domain.trade.model.valobj.TeamRefundSuccessVO;
import com.liubo.domain.trade.model.entity.TradeRefundOrderEntity;

/**
 * @author 68
 * 2026/8/8 13:14
 */
public interface IRefundOrderStrategy {
    void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity);

    void reverseStock(TeamRefundSuccessVO teamRefundSuccessVO) throws Exception;
}
