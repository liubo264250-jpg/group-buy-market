package com.liubo.domain.activity.service;

import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;

/**
 * @author 68
 * 2026/7/25 09:36
 * 首页营销服务接口
 */
public interface IIndexGroupBuyMarketService {
    /**
     * 首页营销试算
     */
    TrialBalanceEntity indexMarketTrial(MarketProductEntity marketProductEntity) throws Exception;
}
