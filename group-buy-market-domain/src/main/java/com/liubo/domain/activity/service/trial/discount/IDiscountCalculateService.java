package com.liubo.domain.activity.service.trial.discount;

import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;

import java.math.BigDecimal;

/**
 * @author 68
 * 2026/7/25 10:38
 */
public interface IDiscountCalculateService {
    /**
     * 折扣计算
     */
    BigDecimal calculateDiscount(String userId, BigDecimal originalPrice, GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount);
}
