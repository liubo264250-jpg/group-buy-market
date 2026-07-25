package com.liubo.domain.activity.service.trial.discount;

import com.liubo.domain.activity.model.valobj.DiscountTypeVO;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author 68
 * 2026/7/25 10:45
 */
public abstract class AbstractDiscountCalculateService implements IDiscountCalculateService {
    @Override
    public BigDecimal calculateDiscount(String userId, BigDecimal originalPrice, GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount) {
        // 1. 人群标签过滤
        if (DiscountTypeVO.TAG.equals(groupBuyDiscount.getDiscountType())) {
            boolean isCrowdRange = filterTagId(userId, groupBuyDiscount.getTagId());
            if (!isCrowdRange) return originalPrice;
        }
        // 2. 折扣优惠计算
        BigDecimal deductionPrice = doCalculate(originalPrice, groupBuyDiscount);
        // 判断折扣后金额，最低支付1分钱
        if (deductionPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("0.01");
        }
        // 结果四舍五入
        return deductionPrice.setScale(2, RoundingMode.HALF_UP);
    }

    protected boolean filterTagId(String userId, String tagId) {
        return true;
    }

    protected abstract BigDecimal doCalculate(BigDecimal originalPrice, GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount);
}
