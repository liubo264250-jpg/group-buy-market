package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.GroupBuyOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author liubo
 * @description 针对表【group_buy_order】的数据库操作Mapper
 * @createDate 2026-07-27 08:11:37
 * @Entity com.liubo.infrastructure.dao.po.GroupBuyOrder
 */
public interface GroupBuyOrderMapper extends BaseMapper<GroupBuyOrder> {

    GroupBuyOrder queryGroupBuyProgress(@Param("teamId") String teamId);

    GroupBuyOrder queryGroupBuyTeamByTeamId(@Param("teamId") String teamId);

    List<GroupBuyOrder> queryGroupBuyProgressByTeamIds(@Param("teamIds") Set<String> teamIds);

    Integer queryAllTeamCount(@Param("teamIds") Set<String> teamIds);

    Integer queryAllTeamCompleteCount(@Param("teamIds") Set<String> teamIds);

    Integer queryAllUserCount(@Param("teamIds") Set<String> teamIds);

    void saveGroupBuyOrder(GroupBuyOrder groupBuyOrder);

    int updateAddLockCount(@Param("teamId") String teamId);

    int updateAddCompleteCount(@Param("teamId") String teamId);

    int updateOrderStatus(@Param("teamId") String teamId, @Param("status") Integer status);

    int unpaid2Refund(@Param("teamId") String teamId, @Param("lockCount") Integer lockCount);

    int paid2Refund(@Param("teamId") String teamId, @Param("lockCount") Integer lockCount, @Param("completeCount") Integer completeCount);

    int paidTeam2Refund(@Param("teamId") String teamId, @Param("lockCount") Integer lockCount, @Param("completeCount") Integer completeCount);

    int paidTeam2RefundFail(@Param("teamId") String teamId, @Param("lockCount") Integer lockCount, @Param("completeCount") Integer completeCount);
}




