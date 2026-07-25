package com.liubo.domain.activity.service.trial.discount.impl;

import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.service.trial.discount.AbstractDiscountCalculateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author 68
 * 2026/7/25 10:53
 */
@Slf4j
@Service("ZK")
public class ZKCalculateService  extends AbstractDiscountCalculateService {
    @Override
    protected BigDecimal doCalculate(BigDecimal originalPrice, GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount) {
        log.info("优惠策略折扣计算:{}", groupBuyDiscount.getDiscountType().getCode());
        // 折扣表达式 0.8折 * 原价
        String marketExpr = groupBuyDiscount.getMarketExpr();
        return new BigDecimal(marketExpr).multiply(originalPrice);
    }
}
