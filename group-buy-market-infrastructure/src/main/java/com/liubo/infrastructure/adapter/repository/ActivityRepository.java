package com.liubo.infrastructure.adapter.repository;

import com.liubo.domain.activity.adapter.repository.IActivityRepository;
import com.liubo.domain.activity.model.valobj.DiscountTypeVO;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.MarketPlanVO;
import com.liubo.domain.activity.model.valobj.SkuVO;
import com.liubo.infrastructure.dao.GroupBuyActivityMapper;
import com.liubo.infrastructure.dao.GroupBuyDiscountMapper;
import com.liubo.infrastructure.dao.SkuMapper;
import com.liubo.infrastructure.dao.po.GroupBuyActivity;
import com.liubo.infrastructure.dao.po.GroupBuyDiscount;
import com.liubo.infrastructure.dao.po.Sku;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author 68
 * 2026/7/25 09:15
 */
@Repository
public class ActivityRepository implements IActivityRepository {

    @Resource
    private SkuMapper skuMapper;

    @Resource
    private GroupBuyActivityMapper groupBuyActivityMapper;

    @Resource
    private GroupBuyDiscountMapper groupBuyDiscountMapper;


    @Override
    public GroupBuyActivityDisCountVO queryGroupBuyActivityDiscountVO(String source, String channel) {
        GroupBuyActivity groupBuyActivityPO = groupBuyActivityMapper.queryValidGroupBuyActivity(source, channel);
        if (groupBuyActivityPO == null) return null;
        String discountId = groupBuyActivityPO.getDiscountId();
        GroupBuyDiscount groupBuyDiscountPO = groupBuyDiscountMapper.queryGroupBuyActivityDiscountByDiscountId(discountId);
        GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount = Optional.ofNullable(groupBuyDiscountPO).map(item -> GroupBuyActivityDisCountVO.GroupBuyDiscount.builder()
                        .discountName(item.getDiscountName())
                        .discountDesc(item.getDiscountDesc())
                        .discountType(DiscountTypeVO.getByCode(item.getDiscountType()))
                        .marketPlan(MarketPlanVO.getByCode(item.getMarketPlan()))
                        .marketExpr(item.getMarketExpr())
                        .tagId(item.getTagId())
                        .build())
                .orElse(null);

        return GroupBuyActivityDisCountVO.builder()
                .activityId(groupBuyActivityPO.getActivityId())
                .activityName(groupBuyActivityPO.getActivityName())
                .source(groupBuyActivityPO.getSource())
                .channel(groupBuyActivityPO.getChannel())
                .goodsId(groupBuyActivityPO.getGoodsId())
                .groupBuyDiscount(groupBuyDiscount)
                .groupType(groupBuyActivityPO.getGroupType())
                .takeLimitCount(groupBuyActivityPO.getTakeLimitCount())
                .target(groupBuyActivityPO.getTarget())
                .validTime(groupBuyActivityPO.getValidTime())
                .status(groupBuyActivityPO.getStatus())
                .startTime(groupBuyActivityPO.getStartTime())
                .endTime(groupBuyActivityPO.getEndTime())
                .tagId(groupBuyActivityPO.getTagId())
                .tagScope(groupBuyActivityPO.getTagScope())
                .build();
    }

    @Override
    public SkuVO querySkuByGoodsId(String goodsId) {
        Sku sku = skuMapper.querySkuByGoodsId(goodsId);
        return Optional.ofNullable(sku)
                .map(item -> SkuVO.builder()
                        .goodsId(item.getGoodsId())
                        .goodsName(item.getGoodsName())
                        .originalPrice(item.getOriginalPrice())
                        .build())
                .orElse(null);
    }
}
