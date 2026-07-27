package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.ScSkuActivity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【sc_sku_activity(渠道商品活动配置关联表)】的数据库操作Mapper
* @createDate 2026-07-25 15:58:52
* @Entity com.liubo.infrastructure.dao.po.ScSkuActivity
*/
public interface ScSkuActivityMapper extends BaseMapper<ScSkuActivity> {

    ScSkuActivity querySCSkuActivityBySCGoodsId(@Param("source") String source,
                                                @Param("channel") String channel,
                                                @Param("goodsId") String goodsId,
                                                @Param("activityId") Long activityId);
}




