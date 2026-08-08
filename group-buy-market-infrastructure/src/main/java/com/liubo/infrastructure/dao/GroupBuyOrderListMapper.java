package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.GroupBuyOrderList;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
* @author liubo
* @description 针对表【group_buy_order_list】的数据库操作Mapper
* @createDate 2026-07-27 08:11:37
* @Entity com.liubo.infrastructure.dao.po.GroupBuyOrderList
*/
public interface GroupBuyOrderListMapper extends BaseMapper<GroupBuyOrderList> {

    GroupBuyOrderList queryMarketPayOrderByOutTradeNo(@Param("userId") String userId, @Param("outTradeNo") String outTradeNo);

    Integer queryOrderCountByActivityId(@Param("activityId") Long activityId, @Param("userId") String userId);

    int updateOrderStatus(@Param("userId") String userId, @Param("outTradeNo") String outTradeNo, @Param("outTradeTime") Date outTradeTime, @Param("status") Integer status);

    List<String> queryGroupBuyCompleteOrderOutTradeNoListByTeamId(@Param("teamId") String teamId);

    List<GroupBuyOrderList> queryInProgressUserGroupBuyOrderDetailListByUserId(@Param("activityId") Long activityId, @Param("userId") String userId, @Param("ownerCount") int ownerCount);

    List<GroupBuyOrderList> queryInProgressUserGroupBuyOrderDetailListByRandom(@Param("activityId") Long activityId, @Param("userId") String userId, @Param("limitCount") int limitCount);

    List<GroupBuyOrderList> queryInProgressUserGroupBuyOrderDetailListByActivityId(@Param("activityId") Long activityId);

    void saveGroupBuyOrderList(GroupBuyOrderList groupBuyOrderList);

    int unpaid2Refund(@Param("userId") String userId,@Param("orderId") String orderId);

    int paid2Refund(@Param("userId") String userId,@Param("orderId")  String orderId);

    int paidTeam2Refund(@Param("userId") String userId,@Param("orderId") String orderId);

    List<GroupBuyOrderList> queryTimeoutUnpaidOrderList();
}




