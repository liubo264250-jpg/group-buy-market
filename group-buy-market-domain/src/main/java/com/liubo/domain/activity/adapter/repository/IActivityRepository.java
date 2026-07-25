package com.liubo.domain.activity.adapter.repository;

import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.SkuVO;

/**
 * @author 68
 * 2026/7/25 09:05
 */
public interface IActivityRepository {
    /**
     * 查询拼团活动折扣信息
     */
    GroupBuyActivityDisCountVO queryGroupBuyActivityDiscountVO(String source, String channel);

    /**
     * 查询拼团商品信息
     */
    SkuVO querySkuByGoodsId(String goodsId);
}
