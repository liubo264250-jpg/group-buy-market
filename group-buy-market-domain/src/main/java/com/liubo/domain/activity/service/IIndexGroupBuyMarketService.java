package com.liubo.domain.activity.service;

import com.liubo.domain.activity.model.entity.MarketProductEntity;
import com.liubo.domain.activity.model.entity.TrialBalanceEntity;
import com.liubo.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import com.liubo.domain.activity.model.valobj.TeamStatisticVO;

import java.util.List;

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

    List<UserGroupBuyOrderDetailEntity> queryInProgressUserGroupBuyOrderDetailList(Long activityId, String userId, int ownerCount, int randomCount);

    TeamStatisticVO queryTeamStatisticByActivityId(Long activityId);
}
