package com.liubo.infrastructure.adapter.repository;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.liubo.domain.support.IdGeneratorFactory;
import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.aggregate.GroupBuyOrderAggregate;
import com.liubo.domain.trade.model.aggregate.GroupBuyTeamSettlementAggregate;
import com.liubo.domain.trade.model.entity.*;
import com.liubo.domain.trade.model.valobj.*;
import com.liubo.infrastructure.dao.GroupBuyActivityMapper;
import com.liubo.infrastructure.dao.GroupBuyOrderListMapper;
import com.liubo.infrastructure.dao.GroupBuyOrderMapper;
import com.liubo.infrastructure.dao.NotifyTaskMapper;
import com.liubo.infrastructure.dao.po.GroupBuyActivity;
import com.liubo.infrastructure.dao.po.GroupBuyOrder;
import com.liubo.infrastructure.dao.po.GroupBuyOrderList;
import com.liubo.infrastructure.dao.po.NotifyTask;
import com.liubo.infrastructure.dcc.DCCService;
import com.liubo.infrastructure.redis.IRedisService;
import com.liubo.types.common.Constants;
import com.liubo.types.enums.ResponseCode;
import com.liubo.types.exception.AppException;
import com.liubo.types.utils.DateUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author 68
 * 2026/7/27 08:54
 */
@Slf4j
@Repository
public class TradeRepository implements ITradeRepository {

    @Resource
    private GroupBuyActivityMapper groupBuyActivityMapper;

    @Resource
    private GroupBuyOrderListMapper groupBuyOrderListMapper;

    @Resource
    private GroupBuyOrderMapper groupBuyOrderMapper;

    @Resource
    private IdGeneratorFactory idGeneratorFactory;

    @Resource
    private NotifyTaskMapper notifyTaskMapper;

    @Resource
    private DCCService dccService;

    @Value("${rocketmq.topic.team_success}")
    private String topicSuccess;

    @Resource
    private IRedisService redisService;

    @Override
    public MarketPayOrderEntity queryMarketPayOrderEntityByOutTradeNo(String userId, String outTradeNo) {
        GroupBuyOrderList groupBuyOrderList = groupBuyOrderListMapper.queryMarketPayOrderByOutTradeNo(userId, outTradeNo);
        return Optional.ofNullable(groupBuyOrderList)
                .map(item -> MarketPayOrderEntity.builder()
                        .teamId(item.getTeamId())
                        .orderId(item.getOrderId())
                        .originalPrice(item.getOriginalPrice())
                        .deductionPrice(item.getDeductionPrice())
                        .payPrice(item.getPayPrice())
                        .tradeOrderStatusVO(TradeOrderStatusVO.getByCode(item.getStatus()))
                        .build())
                .orElse(null);
    }

    @Override
    public GroupBuyProgressVO queryGroupBuyProgress(String teamId) {
        GroupBuyOrder groupBuyOrder = groupBuyOrderMapper.queryGroupBuyProgress(teamId);
        return Optional.ofNullable(groupBuyOrder)
                .map(item -> GroupBuyProgressVO.builder()
                        .targetCount(item.getTargetCount())
                        .completeCount(item.getCompleteCount())
                        .lockCount(item.getLockCount())
                        .build())
                .orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MarketPayOrderEntity lockMarketPayOrder(GroupBuyOrderAggregate groupBuyOrderAggregate) {
        // 判断是否有团，如果有团则更新，无团则新增
        UserEntity userEntity = groupBuyOrderAggregate.getUserEntity();
        PayActivityEntity payActivityEntity = groupBuyOrderAggregate.getPayActivityEntity();
        PayDiscountEntity payDiscountEntity = groupBuyOrderAggregate.getPayDiscountEntity();
        NotifyConfigVO notifyConfigVO = payActivityEntity.getNotifyConfigVO();
        // 判断是否有团 - teamId 为空 - 新团、为不空 - 老团
        String teamId = payActivityEntity.getTeamId();
        Integer validTime = payActivityEntity.getValidTime();
        Date validStartTime = DateUtils.now();
        Date validEndTime = DateUtils.plusMinutes(validStartTime, validTime);
        if (StrUtil.isBlank(teamId)) {
            // 使用 RandomStringUtils.randomNumeric 替代公司里使用的雪花算法UUID
            teamId = RandomStringUtils.randomNumeric(8);
            // 构建拼团订单
            GroupBuyOrder groupBuyOrder = new GroupBuyOrder();
            groupBuyOrder.setTeamId(teamId);
            groupBuyOrder.setActivityId(payActivityEntity.getActivityId());
            groupBuyOrder.setSource(payDiscountEntity.getSource());
            groupBuyOrder.setChannel(payDiscountEntity.getChannel());
            groupBuyOrder.setOriginalPrice(payDiscountEntity.getOriginalPrice());
            groupBuyOrder.setDeductionPrice(payDiscountEntity.getDeductionPrice());
            groupBuyOrder.setPayPrice(payDiscountEntity.getPayPrice());
            groupBuyOrder.setTargetCount(payActivityEntity.getTargetCount());
            groupBuyOrder.setCompleteCount(0);
            groupBuyOrder.setLockCount(1);
            groupBuyOrder.setStatus(0);
            groupBuyOrder.setValidStartTime(validStartTime);
            groupBuyOrder.setValidEndTime(validEndTime);
            groupBuyOrder.setNotifyUrl(notifyConfigVO.getNotifyUrl());
            groupBuyOrder.setNotifyType(notifyConfigVO.getNotifyType().getCode());
            // 写入记录
            groupBuyOrderMapper.saveGroupBuyOrder(groupBuyOrder);
        } else {
            // 更新记录 - 如果更新记录不等于1，则表示拼团已满，抛出异常
            int updateAddTargetCount = groupBuyOrderMapper.updateAddLockCount(teamId);
            if (1 != updateAddTargetCount) {
                throw new AppException(ResponseCode.E0005);
            }
        }
        // 使用 RandomStringUtils.randomNumeric 替代公司里使用的雪花算法UUID
        String orderId = String.valueOf(idGeneratorFactory.nextId(Constants.Ids.SnowFlake));
        GroupBuyOrderList groupBuyOrderListReq = new GroupBuyOrderList();
        groupBuyOrderListReq.setUserId(userEntity.getUserId());
        groupBuyOrderListReq.setTeamId(teamId);
        groupBuyOrderListReq.setOrderId(orderId);
        groupBuyOrderListReq.setActivityId(payActivityEntity.getActivityId());
        groupBuyOrderListReq.setStartTime(payActivityEntity.getStartTime());
        groupBuyOrderListReq.setEndTime(payActivityEntity.getEndTime());
        groupBuyOrderListReq.setGoodsId(payDiscountEntity.getGoodsId());
        groupBuyOrderListReq.setSource(payDiscountEntity.getSource());
        groupBuyOrderListReq.setChannel(payDiscountEntity.getChannel());
        groupBuyOrderListReq.setOriginalPrice(payDiscountEntity.getOriginalPrice());
        groupBuyOrderListReq.setDeductionPrice(payDiscountEntity.getDeductionPrice());
        groupBuyOrderListReq.setPayPrice(payDiscountEntity.getPayPrice());
        groupBuyOrderListReq.setStatus(TradeOrderStatusVO.CREATE.getCode());
        groupBuyOrderListReq.setOutTradeNo(payDiscountEntity.getOutTradeNo());
        try {
            // 写入拼团记录
            groupBuyOrderListMapper.saveGroupBuyOrderList(groupBuyOrderListReq);
        } catch (DuplicateKeyException e) {
            throw new AppException(ResponseCode.INDEX_EXCEPTION);
        }
        return MarketPayOrderEntity.builder()
                .orderId(orderId)
                .payPrice(payDiscountEntity.getPayPrice())
                .originalPrice(payDiscountEntity.getOriginalPrice())
                .deductionPrice(payDiscountEntity.getDeductionPrice())
                .tradeOrderStatusVO(TradeOrderStatusVO.CREATE)
                .build();
    }

    @Override
    public GroupBuyActivityEntity queryGroupBuyActivityEntityByActivityId(Long activityId) {
        GroupBuyActivity groupBuyActivity = groupBuyActivityMapper.queryGroupBuyActivityByActivityId(activityId);
        return Optional.ofNullable(groupBuyActivity)
                .map(item -> GroupBuyActivityEntity.builder()
                        .activityId(item.getActivityId())
                        .discountId(item.getDiscountId())
                        .groupType(GroupTypeVO.getByCode(item.getGroupType()))
                        .takeLimitCount(item.getTakeLimitCount())
                        .target(item.getTarget())
                        .validTime(item.getValidTime())
                        .status(ActivityStatusVO.getByCode(item.getStatus()))
                        .startTime(item.getStartTime())
                        .endTime(item.getEndTime())
                        .tagId(item.getTagId())
                        .tagScope(item.getTagScope())
                        .build())
                .orElse(null);
    }

    @Override
    public Integer queryOrderCountByActivityId(Long activityId, String userId) {
        return groupBuyOrderListMapper.queryOrderCountByActivityId(activityId, userId);
    }

    @Override
    public GroupBuyTeamEntity queryGroupBuyTeamEntityByTeamId(String teamId) {
        GroupBuyOrder groupBuyOrder = groupBuyOrderMapper.queryGroupBuyTeamByTeamId(teamId);
        return Optional.ofNullable(groupBuyOrder)
                .map(item -> GroupBuyTeamEntity.builder()
                        .teamId(item.getTeamId())
                        .activityId(item.getActivityId())
                        .source(item.getSource())
                        .channel(item.getChannel())
                        .originalPrice(item.getOriginalPrice())
                        .deductionPrice(item.getDeductionPrice())
                        .payPrice(item.getPayPrice())
                        .targetCount(item.getTargetCount())
                        .completeCount(item.getCompleteCount())
                        .lockCount(item.getLockCount())
                        .status(GroupBuyTeamStatusVO.getByCode(item.getStatus()))
                        .validStartTime(item.getValidStartTime())
                        .validEndTime(item.getValidEndTime())
                        .notifyConfigVO(NotifyConfigVO
                                .builder()
                                .notifyType(NotifyTypeVO.getByCode(item.getNotifyType()))
                                .notifyUrl(item.getNotifyUrl())
                                .notifyMQ(topicSuccess)
                                .build())
                        .build())
                .orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NotifyTaskEntity settlementMarketPayOrder(GroupBuyTeamSettlementAggregate groupBuyTeamSettlementAggregate) {
        UserEntity userEntity = groupBuyTeamSettlementAggregate.getUserEntity();
        GroupBuyTeamEntity groupBuyTeamEntity = groupBuyTeamSettlementAggregate.getGroupBuyTeamEntity();
        TradePaySuccessEntity tradePaySuccessEntity = groupBuyTeamSettlementAggregate.getTradePaySuccessEntity();
        String userId = userEntity.getUserId();
        String outTradeNo = tradePaySuccessEntity.getOutTradeNo();
        Date outTradeTime = tradePaySuccessEntity.getOutTradeTime();
        String teamId = groupBuyTeamEntity.getTeamId();
        NotifyConfigVO notifyConfigVO = groupBuyTeamEntity.getNotifyConfigVO();
        // 更新拼团订单明细状态为消费完成
        int updateOrderListStatusCount = groupBuyOrderListMapper.updateOrderStatus(userId, outTradeNo, outTradeTime, TradeOrderStatusVO.COMPLETE.getCode());
        if (1 != updateOrderListStatusCount) {
            throw new AppException(ResponseCode.E0005);
        }
        // 更新拼团拼团完成数量+1
        int updateAddCount = groupBuyOrderMapper.updateAddCompleteCount(teamId);
        if (1 != updateAddCount) {
            throw new AppException(ResponseCode.E0005);
        }

        // 判断是否拼团完成，拼团完成发送消息
        // 3. 更新拼团完成状态
        if (groupBuyTeamEntity.getTargetCount() - groupBuyTeamEntity.getCompleteCount() == 1) {
            int updateOrderStatusCount = groupBuyOrderMapper.updateOrderStatus(groupBuyTeamEntity.getTeamId(), GroupBuyTeamStatusVO.SUCCESS.getCode());
            if (1 != updateOrderStatusCount) {
                throw new AppException(ResponseCode.E0005);
            }

            // 查询拼团交易完成外部单号列表
            List<String> outTradeNoList = groupBuyOrderListMapper.queryGroupBuyCompleteOrderOutTradeNoListByTeamId(groupBuyTeamEntity.getTeamId());

            // 拼团完成写入回调任务记录
            NotifyTask notifyTask = new NotifyTask();
            notifyTask.setActivityId(groupBuyTeamEntity.getActivityId());
            notifyTask.setTeamId(groupBuyTeamEntity.getTeamId());
            notifyTask.setNotifyType(notifyConfigVO.getNotifyType().getCode());
            notifyTask.setNotifyMQ(NotifyTypeVO.MQ.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyMQ() : null);
            notifyTask.setNotifyUrl(NotifyTypeVO.HTTP.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyUrl() : null);
            notifyTask.setNotifyCount(0);
            notifyTask.setNotifyStatus(0);
            notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
                put("teamId", groupBuyTeamEntity.getTeamId());
                put("outTradeNoList", outTradeNoList);
            }}));

            notifyTaskMapper.saveNotifyTask(notifyTask);
            return NotifyTaskEntity.builder()
                    .teamId(notifyTask.getTeamId())
                    .notifyType(notifyTask.getNotifyType())
                    .notifyMQ(notifyTask.getNotifyMQ())
                    .notifyUrl(notifyTask.getNotifyUrl())
                    .notifyCount(notifyTask.getNotifyCount())
                    .parameterJson(notifyTask.getParameterJson())
                    .build();
        }
        return null;
    }

    @Override
    public boolean isSCBlackIntercept(String source, String channel) {
        return dccService.isSCBlackIntercept(source, channel);
    }

    @Override
    public List<NotifyTaskEntity> queryUnExecutedNotifyTaskList(String teamId) {
        List<NotifyTask> notifyTasks = notifyTaskMapper.queryUnExecutedNotifyTaskList(teamId);
        return notifyTasks.stream()
                .map(item -> NotifyTaskEntity.builder()
                        .activityId(item.getActivityId())
                        .teamId(item.getTeamId())
                        .notifyUrl(item.getNotifyUrl())
                        .notifyCount(item.getNotifyCount())
                        .notifyStatus(NotifyStatusVO.getByCode(item.getNotifyStatus()))
                        .parameterJson(item.getParameterJson())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public int updateNotifyTaskStatus(String teamId, NotifyStatusVO notifyStatusVO) {
        return notifyTaskMapper.updateNotifyTaskStatus(teamId, notifyStatusVO.getCode());
    }

    @Override
    public boolean occupyTeamStock(String teamStockKey, String recoveryTeamStockKey, Integer target, Integer validTime) {
        Long recoveryCount = redisService.getAtomicLong(recoveryTeamStockKey);
        recoveryCount = null == recoveryCount ? 0 : recoveryCount;

        long occupy = redisService.incr(teamStockKey) + 1;

        if (occupy > target + recoveryCount) {
            redisService.setAtomicLong(teamStockKey, target);
            return false;
        }
        String lockKey = teamStockKey + Constants.UNDERLINE + occupy;
        Boolean lock = redisService.setNx(lockKey, validTime + 60, TimeUnit.MINUTES);
        if (!lock) {
            log.info("组队库存加锁失败 {}", lockKey);
        }
        return false;
    }

    @Override
    public void recoveryTeamStock(String recoveryTeamStockKey, Integer validTime) {
        if (StrUtil.isBlank(recoveryTeamStockKey)) return;
        redisService.incr(recoveryTeamStockKey);
    }
}
