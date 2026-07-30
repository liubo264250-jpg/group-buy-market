package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.GroupBuyActivity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【group_buy_activity(拼团活动)】的数据库操作Mapper
* @createDate 2026-07-25 15:58:52
* @Entity com.liubo.infrastructure.dao.po.GroupBuyActivity
*/
public interface GroupBuyActivityMapper extends BaseMapper<GroupBuyActivity> {

    GroupBuyActivity queryValidGroupBuyActivityId(@Param("activityId") Long activityId);

    GroupBuyActivity queryGroupBuyActivityByActivityId(@Param("activityId") Long activityId);
}




