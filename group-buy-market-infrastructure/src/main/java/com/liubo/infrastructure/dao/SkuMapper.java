package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.Sku;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【sku(商品信息)】的数据库操作Mapper
* @createDate 2026-07-25 15:58:52
* @Entity com.liubo.infrastructure.dao.po.Sku
*/
public interface SkuMapper extends BaseMapper<Sku> {

    Sku querySkuByGoodsId(@Param("goodsId") String goodsId);
}




