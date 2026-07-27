package com.liubo.infrastructure.adapter.repository;

import com.liubo.domain.activity.adapter.repository.IActivityRepository;
import com.liubo.domain.activity.model.entity.SCSkuActivityEntity;
import com.liubo.domain.activity.model.valobj.DiscountTypeVO;
import com.liubo.domain.activity.model.valobj.GroupBuyActivityDisCountVO;
import com.liubo.domain.activity.model.valobj.MarketPlanVO;
import com.liubo.domain.activity.model.valobj.SkuVO;
import com.liubo.infrastructure.dao.*;
import com.liubo.infrastructure.dao.po.GroupBuyActivity;
import com.liubo.infrastructure.dao.po.GroupBuyDiscount;
import com.liubo.infrastructure.dao.po.ScSkuActivity;
import com.liubo.infrastructure.dao.po.Sku;
import com.liubo.infrastructure.dcc.DCCService;
import com.liubo.infrastructure.redis.IRedisService;
import jakarta.annotation.Resource;
import org.redisson.api.RBitSet;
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

    @Resource
    private ScSkuActivityMapper scSkuActivityMapper;

    @Resource
    private IRedisService redisService;

    @Resource
    private DCCService dccService;

    @Override
    public SCSkuActivityEntity querySCSkuActivityEntityBySCGoodsId(String source, String channel, String goodsId,Long activityId) {
        ScSkuActivity scSkuActivityPO = scSkuActivityMapper.querySCSkuActivityBySCGoodsId(source, channel, goodsId,activityId);
        return Optional.ofNullable(scSkuActivityPO)
                .map(item -> SCSkuActivityEntity.builder()
                        .activityId(item.getActivityId())
                        .source(item.getSource())
                        .channel(item.getChannel())
                        .goodsId(item.getGoodsId())
                        .build())
                .orElse(null);
    }

    @Override
    public GroupBuyActivityDisCountVO queryGroupBuyActivityDiscountVO(Long activityId) {
        GroupBuyActivity groupBuyActivityPO = groupBuyActivityMapper.queryValidGroupBuyActivityId(activityId);
        String discountId = groupBuyActivityPO.getDiscountId();
        GroupBuyDiscount groupBuyDiscountPO = groupBuyDiscountMapper.queryGroupBuyActivityDiscountByDiscountId(discountId);
        GroupBuyActivityDisCountVO.GroupBuyDiscount groupBuyDiscount = Optional.ofNullable(groupBuyDiscountPO)
                .map(item -> GroupBuyActivityDisCountVO.GroupBuyDiscount.builder()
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

    @Override
    public boolean isTagCrowdRange(String tagId, String userId) {
        RBitSet bitSet = redisService.getBitSet(tagId);
        if (!bitSet.isExists()) return false;
        // 判断用户是否存在人群中
        return bitSet.get(redisService.getIndexFromUserId(userId));
    }

    @Override
    public boolean cutRange(String userId) {
        return dccService.isCutRange(userId);
    }

    @Override
    public boolean downgradeSwitch() {
        return dccService.isDowngradeSwitch();
    }
}
