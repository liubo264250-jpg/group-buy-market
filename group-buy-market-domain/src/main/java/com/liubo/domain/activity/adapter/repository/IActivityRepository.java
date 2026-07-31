package com.liubo.domain.activity.adapter.repository;

import com.liubo.domain.activity.model.entity.SCSkuActivityEntity;
import com.liubo.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.SkuVO;
import com.liubo.domain.activity.model.valobj.TeamStatisticVO;

import java.util.List;

/**
 * @author 68
 * 2026/7/25 09:05
 */
public interface IActivityRepository {
    /**
     * 查询渠道商品活动信息
     */
    SCSkuActivityEntity querySCSkuActivityEntityBySCGoodsId(String source, String channel, String goodsId,Long activityId);

    /**
     * 查询拼团活动折扣信息
     */
    GroupBuyActivityDisCountVO queryGroupBuyActivityDiscountVO(Long activityId);

    /**
     * 查询拼团商品信息
     */
    SkuVO querySkuByGoodsId(String goodsId);

    /**
     * 用户是否在人群范围内
     */
    boolean isTagCrowdRange(String tagId, String userId);

    /**
     * 切量范围判断
     */
    boolean cutRange(String userId);

    /**
     * 判断是否降级
     */
    boolean downgradeSwitch();

    List<UserGroupBuyOrderDetailEntity> queryInProgressUserGroupBuyOrderDetailListByOwner(Long activityId, String userId, int ownerCount);

    List<UserGroupBuyOrderDetailEntity> queryInProgressUserGroupBuyOrderDetailListByRandom(Long activityId, String userId, int randomCount);

    TeamStatisticVO queryTeamStatisticByActivityId(Long activityId);
}
