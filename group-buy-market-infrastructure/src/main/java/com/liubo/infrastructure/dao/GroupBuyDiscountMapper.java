package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.GroupBuyDiscount;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【group_buy_discount】的数据库操作Mapper
* @createDate 2026-07-24 09:05:12
* @Entity com.liubo.infrastructure.dao.po.GroupBuyDiscount
*/
public interface GroupBuyDiscountMapper extends BaseMapper<GroupBuyDiscount> {

    GroupBuyDiscount queryGroupBuyActivityDiscountByDiscountId(@Param("discountId") String discountId);
}




