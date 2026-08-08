package com.liubo.infrastructure.adapter.repository;

import com.liubo.domain.activity.adapter.repository.IActivityRepository;
import com.liubo.domain.activity.model.entity.SCSkuActivityEntity;
import com.liubo.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import com.liubo.domain.activity.model.valobj.*;
import com.liubo.infrastructure.dao.*;
import com.liubo.infrastructure.dao.po.*;
import com.liubo.infrastructure.dcc.DCCService;
import com.liubo.infrastructure.redis.IRedisService;
import jakarta.annotation.Resource;
import org.redisson.api.RBitSet;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 68
 * 2026/7/25 09:15
 */
@Repository
public class ActivityRepository extends AbstractRepository implements IActivityRepository {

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

    @Resource
    private GroupBuyOrderMapper groupBuyOrderMapper;

    @Resource
    private GroupBuyOrderListMapper groupBuyOrderListMapper;

    @Override
    public SCSkuActivityEntity querySCSkuActivityEntityBySCGoodsId(String source, String channel, String goodsId, Long activityId) {
        ScSkuActivity scSkuActivityPO = scSkuActivityMapper.querySCSkuActivityBySCGoodsId(source, channel, goodsId, activityId);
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
        String groupBuyActivityCacheKey = GroupBuyActivity.cacheRedisKey(activityId);
        GroupBuyActivity groupBuyActivityPO = getFromCacheDB(groupBuyActivityCacheKey, () -> groupBuyActivityMapper.queryValidGroupBuyActivityId(activityId));
        if (null == groupBuyActivityPO) return null;

        String discountId = groupBuyActivityPO.getDiscountId();
        String groupBuyDiscountCacheKey = GroupBuyDiscount.cacheRedisKey(discountId);
        GroupBuyDiscount groupBuyDiscountPO = getFromCacheDB(groupBuyDiscountCacheKey, () -> groupBuyDiscountMapper.queryGroupBuyActivityDiscountByDiscountId(discountId));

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

    @Override
    public List<UserGroupBuyOrderDetailEntity> queryInProgressUserGroupBuyOrderDetailListByOwner(Long activityId, String userId, int ownerCount) {
        // 1. 根据用户ID、活动ID，查询用户参与的拼团队伍
        List<GroupBuyOrderList> groupBuyOrderLists = groupBuyOrderListMapper.queryInProgressUserGroupBuyOrderDetailListByUserId(activityId, userId, ownerCount);
        if (null == groupBuyOrderLists || groupBuyOrderLists.isEmpty()) return null;

        // 2. 过滤队伍获取 TeamId
        Set<String> teamIds = groupBuyOrderLists.stream()
                .map(GroupBuyOrderList::getTeamId)
                .filter(teamId -> teamId != null && !teamId.isEmpty()) // 过滤非空和非空字符串
                .collect(Collectors.toSet());

        // 3. 查询队伍明细，组装Map结构
        List<GroupBuyOrder> groupBuyOrders = groupBuyOrderMapper.queryGroupBuyProgressByTeamIds(teamIds);
        if (null == groupBuyOrders || groupBuyOrders.isEmpty()) return null;

        Map<String, GroupBuyOrder> groupBuyOrderMap = groupBuyOrders.stream()
                .collect(Collectors.toMap(GroupBuyOrder::getTeamId, order -> order));

        // 4. 转换数据
        List<UserGroupBuyOrderDetailEntity> userGroupBuyOrderDetailEntities = new ArrayList<>();
        for (GroupBuyOrderList groupBuyOrderList : groupBuyOrderLists) {
            String teamId = groupBuyOrderList.getTeamId();
            GroupBuyOrder groupBuyOrder = groupBuyOrderMap.get(teamId);
            if (null == groupBuyOrder) continue;

            UserGroupBuyOrderDetailEntity userGroupBuyOrderDetailEntity = UserGroupBuyOrderDetailEntity.builder()
                    .userId(groupBuyOrderList.getUserId())
                    .teamId(groupBuyOrder.getTeamId())
                    .activityId(groupBuyOrder.getActivityId())
                    .targetCount(groupBuyOrder.getTargetCount())
                    .completeCount(groupBuyOrder.getCompleteCount())
                    .lockCount(groupBuyOrder.getLockCount())
                    .validStartTime(groupBuyOrder.getValidStartTime())
                    .validEndTime(groupBuyOrder.getValidEndTime())
                    .outTradeNo(groupBuyOrderList.getOutTradeNo())
                    .source(groupBuyOrderList.getSource())
                    .channel(groupBuyOrderList.getChannel())
                    .build();

            userGroupBuyOrderDetailEntities.add(userGroupBuyOrderDetailEntity);
        }

        return userGroupBuyOrderDetailEntities;
    }

    @Override
    public List<UserGroupBuyOrderDetailEntity> queryInProgressUserGroupBuyOrderDetailListByRandom(Long activityId, String userId, int randomCount) {
        // 1. 根据用户ID、活动ID，查询用户参与的拼团队伍
        List<GroupBuyOrderList> groupBuyOrderLists = groupBuyOrderListMapper.queryInProgressUserGroupBuyOrderDetailListByRandom(activityId, userId, randomCount * 2);
        if (null == groupBuyOrderLists || groupBuyOrderLists.isEmpty()) return null;

        // 判断总量是否大于 randomCount
        if (groupBuyOrderLists.size() > randomCount) {
            // 随机打乱列表
            Collections.shuffle(groupBuyOrderLists);
            // 获取前 randomCount 个元素
            groupBuyOrderLists = groupBuyOrderLists.subList(0, randomCount);
        }

        // 2. 过滤队伍获取 TeamId
        Set<String> teamIds = groupBuyOrderLists.stream()
                .map(GroupBuyOrderList::getTeamId)
                .filter(teamId -> teamId != null && !teamId.isEmpty()) // 过滤非空和非空字符串
                .collect(Collectors.toSet());

        // 3. 查询队伍明细，组装Map结构
        List<GroupBuyOrder> groupBuyOrders = groupBuyOrderMapper.queryGroupBuyProgressByTeamIds(teamIds);
        if (null == groupBuyOrders || groupBuyOrders.isEmpty()) return null;

        Map<String, GroupBuyOrder> groupBuyOrderMap = groupBuyOrders.stream()
                .collect(Collectors.toMap(GroupBuyOrder::getTeamId, order -> order));

        // 4. 转换数据
        List<UserGroupBuyOrderDetailEntity> userGroupBuyOrderDetailEntities = new ArrayList<>();
        for (GroupBuyOrderList groupBuyOrderList : groupBuyOrderLists) {
            String teamId = groupBuyOrderList.getTeamId();
            GroupBuyOrder groupBuyOrder = groupBuyOrderMap.get(teamId);
            if (null == groupBuyOrder) continue;

            UserGroupBuyOrderDetailEntity userGroupBuyOrderDetailEntity = UserGroupBuyOrderDetailEntity.builder()
                    .userId(groupBuyOrderList.getUserId())
                    .teamId(groupBuyOrder.getTeamId())
                    .activityId(groupBuyOrder.getActivityId())
                    .targetCount(groupBuyOrder.getTargetCount())
                    .completeCount(groupBuyOrder.getCompleteCount())
                    .lockCount(groupBuyOrder.getLockCount())
                    .validStartTime(groupBuyOrder.getValidStartTime())
                    .validEndTime(groupBuyOrder.getValidEndTime())
                    .source(groupBuyOrderList.getSource())
                    .channel(groupBuyOrderList.getChannel())
                    .build();

            userGroupBuyOrderDetailEntities.add(userGroupBuyOrderDetailEntity);
        }

        return userGroupBuyOrderDetailEntities;
    }

    @Override
    public TeamStatisticVO queryTeamStatisticByActivityId(Long activityId) {
        // 1. 根据活动ID查询拼团队伍
        List<GroupBuyOrderList> groupBuyOrderLists = groupBuyOrderListMapper.queryInProgressUserGroupBuyOrderDetailListByActivityId(activityId);

        if (null == groupBuyOrderLists || groupBuyOrderLists.isEmpty()) {
            return new TeamStatisticVO(0, 0, 0);
        }

        // 2. 过滤队伍获取 TeamId
        Set<String> teamIds = groupBuyOrderLists.stream()
                .map(GroupBuyOrderList::getTeamId)
                .filter(teamId -> teamId != null && !teamId.isEmpty()) // 过滤非空和非空字符串
                .collect(Collectors.toSet());

        // 3. 统计数据
        Integer allTeamCount = groupBuyOrderMapper.queryAllTeamCount(teamIds);
        Integer allTeamCompleteCount = groupBuyOrderMapper.queryAllTeamCompleteCount(teamIds);
        Integer allTeamUserCount = groupBuyOrderMapper.queryAllUserCount(teamIds);

        // 4. 构建对象
        return TeamStatisticVO.builder()
                .allTeamCount(allTeamCount)
                .allTeamCompleteCount(allTeamCompleteCount)
                .allTeamUserCount(allTeamUserCount)
                .build();
    }
}
