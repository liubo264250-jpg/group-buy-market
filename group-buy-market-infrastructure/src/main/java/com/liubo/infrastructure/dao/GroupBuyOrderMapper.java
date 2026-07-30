package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.GroupBuyOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【group_buy_order】的数据库操作Mapper
* @createDate 2026-07-27 08:11:37
* @Entity com.liubo.infrastructure.dao.po.GroupBuyOrder
*/
public interface GroupBuyOrderMapper extends BaseMapper<GroupBuyOrder> {

    GroupBuyOrder queryGroupBuyProgress(@Param("teamId") String teamId);

    GroupBuyOrder queryGroupBuyTeamByTeamId(@Param("teamId") String teamId);

    void saveGroupBuyOrder(GroupBuyOrder groupBuyOrder);

    int updateAddLockCount(@Param("teamId") String teamId);

    int updateAddCompleteCount(@Param("teamId") String teamId);

    int updateOrderStatus(@Param("teamId") String teamId, @Param("status") Integer status);
}




