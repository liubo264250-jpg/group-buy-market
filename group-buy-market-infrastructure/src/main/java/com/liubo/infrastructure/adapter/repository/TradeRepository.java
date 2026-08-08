package com.liubo.infrastructure.adapter.repository;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.liubo.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import com.liubo.domain.support.IdGeneratorFactory;
import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.aggregate.GroupBuyOrderAggregate;
import com.liubo.domain.trade.model.aggregate.GroupBuyRefundAggregate;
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

import java.util.*;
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

    @Value("${rocketmq.topic.team_refund}")
    private String topicTeamRefund;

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
            int updateOrderStatusCount = groupBuyOrderMapper.updateOrderStatus(groupBuyTeamEntity.getTeamId(), GroupBuyTeamStatusVO.COMPLETE.getCode());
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
            notifyTask.setNotifyCategory(TaskNotifyCategoryVO.TRADE_SETTLEMENT.getCode());
            notifyTask.setNotifyMQ(NotifyTypeVO.MQ.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyMQ() : null);
            notifyTask.setNotifyUrl(NotifyTypeVO.HTTP.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyUrl() : null);
            notifyTask.setNotifyCount(0);
            notifyTask.setNotifyStatus(0);
            notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
                put("teamId", groupBuyTeamEntity.getTeamId());
                put("outTradeNoList", outTradeNoList);
            }}));
            notifyTask.setUuid(teamId + Constants.UNDERLINE + TaskNotifyCategoryVO.TRADE_SETTLEMENT.getCode() + Constants.UNDERLINE + outTradeNo);
            notifyTaskMapper.saveNotifyTask(notifyTask);
            return NotifyTaskEntity.builder()
                    .teamId(notifyTask.getTeamId())
                    .notifyType(notifyTask.getNotifyType())
                    .notifyMQ(notifyTask.getNotifyMQ())
                    .notifyUrl(notifyTask.getNotifyUrl())
                    .notifyCount(notifyTask.getNotifyCount())
                    .parameterJson(notifyTask.getParameterJson())
                    .uuid(notifyTask.getUuid())
                    .notifyCategory(notifyTask.getNotifyCategory())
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
                        .notifyCategory(item.getNotifyCategory())
                        .notifyUrl(item.getNotifyUrl())
                        .notifyCount(item.getNotifyCount())
                        .notifyStatus(NotifyStatusVO.getByCode(item.getNotifyStatus()))
                        .parameterJson(item.getParameterJson())
                        .uuid(item.getUuid())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public int updateNotifyTaskStatus(String teamId, NotifyStatusVO notifyStatusVO,String uuid) {
        return notifyTaskMapper.updateNotifyTaskStatus(teamId, notifyStatusVO.getCode(), uuid);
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NotifyTaskEntity unpaid2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate) {
        TradeRefundOrderEntity tradeRefundOrderEntity = groupBuyRefundAggregate.getTradeRefundOrderEntity();
        GroupBuyProgressVO groupBuyProgress = groupBuyRefundAggregate.getGroupBuyProgress();

        String userId = tradeRefundOrderEntity.getUserId();
        String orderId = tradeRefundOrderEntity.getOrderId();
        int updateUnpaid2RefundCount = groupBuyOrderListMapper.unpaid2Refund(userId, orderId);
        if (1 != updateUnpaid2RefundCount) {
            log.error("逆向流程，更新订单状态(退单)失败 {} {}", userId, orderId);
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        String teamId = tradeRefundOrderEntity.getTeamId();
        Integer lockCount = groupBuyProgress.getLockCount();

        int updateTeamUnpaid2Refund = groupBuyOrderMapper.unpaid2Refund(teamId,lockCount);
        if (1 != updateTeamUnpaid2Refund) {
            log.error("逆向流程，更新组队记录(退单)失败 {} {}", userId, orderId);
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }
        // 本地消息任务表
        NotifyTask notifyTask = new NotifyTask();
        notifyTask.setActivityId(tradeRefundOrderEntity.getActivityId());
        notifyTask.setTeamId(tradeRefundOrderEntity.getTeamId());
        notifyTask.setNotifyCategory(TaskNotifyCategoryVO.TRADE_UNPAID2REFUND.getCode());
        notifyTask.setNotifyType(NotifyTypeVO.MQ.getCode());
        notifyTask.setNotifyMQ(topicTeamRefund);
        notifyTask.setNotifyCount(0);
        notifyTask.setNotifyStatus(0);
        notifyTask.setUuid(tradeRefundOrderEntity.getTeamId() + Constants.UNDERLINE + TaskNotifyCategoryVO.TRADE_UNPAID2REFUND.getCode() + Constants.UNDERLINE + tradeRefundOrderEntity.getOrderId());

        notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
            put("type", RefundTypeVO.UNPAID_UNLOCK.getCode());
            put("userId", tradeRefundOrderEntity.getUserId());
            put("teamId", tradeRefundOrderEntity.getTeamId());
            put("orderId", tradeRefundOrderEntity.getOrderId());
            put("outTradeNo", tradeRefundOrderEntity.getOutTradeNo());
            put("activityId", tradeRefundOrderEntity.getActivityId());
        }}));

        notifyTaskMapper.saveNotifyTask(notifyTask);

        return NotifyTaskEntity.builder()
                .teamId(notifyTask.getTeamId())
                .notifyType(notifyTask.getNotifyType())
                .notifyMQ(notifyTask.getNotifyMQ())
                .notifyCount(notifyTask.getNotifyCount())
                .parameterJson(notifyTask.getParameterJson())
                .uuid(notifyTask.getUuid())
                .build();

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NotifyTaskEntity paid2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate) {
        TradeRefundOrderEntity tradeRefundOrderEntity = groupBuyRefundAggregate.getTradeRefundOrderEntity();
        GroupBuyProgressVO groupBuyProgress = groupBuyRefundAggregate.getGroupBuyProgress();
        // 保留userId，企业中往往会根据 userId 作为分库分表路由键，如果将来做分库分表也可以方便处理
        String userId = tradeRefundOrderEntity.getUserId();
        String orderId = tradeRefundOrderEntity.getOrderId();

        int updatePaid2RefundCount = groupBuyOrderListMapper.paid2Refund(userId,orderId);
        if (1 != updatePaid2RefundCount) {
            log.error("逆向流程-paid2Refund，更新订单状态(退单)失败 {} {}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }
        String teamId = tradeRefundOrderEntity.getTeamId();
        Integer lockCount = groupBuyProgress.getLockCount();
        Integer completeCount = groupBuyProgress.getCompleteCount();
        int updateTeamPaid2Refund = groupBuyOrderMapper.paid2Refund(teamId,lockCount,completeCount);
        if (1 != updateTeamPaid2Refund) {
            log.error("逆向流程-paid2Refund，更新组队记录(退单)失败 {} {}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        // 本地消息任务表
        NotifyTask notifyTask = new NotifyTask();
        notifyTask.setActivityId(tradeRefundOrderEntity.getActivityId());
        notifyTask.setTeamId(teamId);
        notifyTask.setNotifyType(NotifyTypeVO.MQ.getCode());
        notifyTask.setNotifyCategory(TaskNotifyCategoryVO.TRADE_PAID2REFUND.getCode());
        notifyTask.setNotifyMQ(topicTeamRefund);
        notifyTask.setNotifyCount(0);
        notifyTask.setNotifyStatus(0);
        notifyTask.setUuid(tradeRefundOrderEntity.getTeamId() + Constants.UNDERLINE + TaskNotifyCategoryVO.TRADE_PAID2REFUND.getCode() + Constants.UNDERLINE + tradeRefundOrderEntity.getOrderId());
        notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
            put("type", RefundTypeVO.PAID_UNFORMED.getCode());
            put("userId", tradeRefundOrderEntity.getUserId());
            put("teamId", teamId);
            put("orderId", tradeRefundOrderEntity.getOrderId());
            put("outTradeNo", tradeRefundOrderEntity.getOutTradeNo());
            put("activityId", tradeRefundOrderEntity.getActivityId());
        }}));

        notifyTaskMapper.saveNotifyTask(notifyTask);
        return NotifyTaskEntity.builder()
                .teamId(notifyTask.getTeamId())
                .notifyType(notifyTask.getNotifyType())
                .notifyMQ(notifyTask.getNotifyMQ())
                .notifyCount(notifyTask.getNotifyCount())
                .parameterJson(notifyTask.getParameterJson())
                .uuid(notifyTask.getUuid())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NotifyTaskEntity paidTeam2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate) {
        TradeRefundOrderEntity tradeRefundOrderEntity = groupBuyRefundAggregate.getTradeRefundOrderEntity();
        GroupBuyProgressVO groupBuyProgress = groupBuyRefundAggregate.getGroupBuyProgress();
        GroupTypeVO groupTypeVO = groupBuyRefundAggregate.getGroupTypeVO();

        String userId = tradeRefundOrderEntity.getUserId();
        String orderId = tradeRefundOrderEntity.getOrderId();

        int updatePaid2RefundCount = groupBuyOrderListMapper.paidTeam2Refund(userId,orderId);
        if (1 != updatePaid2RefundCount) {
            log.error("逆向流程-paidTeam2Refund，更新订单状态(退单)失败 {} {}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }
        String teamId = tradeRefundOrderEntity.getTeamId();
        Integer lockCount = groupBuyProgress.getLockCount();
        Integer completeCount = groupBuyProgress.getCompleteCount();

        // 根据拼团组队量更新状态。组队最后一个人->更新组队失败，组队还有其他人->更新组队完成含退单
        if (GroupTypeVO.COMPLETE_FAIL.equals(groupTypeVO)) {
            int updateTeamPaid2Refund = groupBuyOrderMapper.paidTeam2Refund(teamId,lockCount,completeCount);
            if (1 != updateTeamPaid2Refund) {
                log.error("逆向流程-paidTeam2Refund，更新组队记录(退单)失败 {} {}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getOrderId());
                throw new AppException(ResponseCode.UPDATE_ZERO);
            }
        } else if (GroupTypeVO.FAIL.equals(groupTypeVO)){
            int updateTeamPaid2RefundFail = groupBuyOrderMapper.paidTeam2RefundFail(teamId,lockCount,completeCount);
            if (1 != updateTeamPaid2RefundFail) {
                log.error("逆向流程-updateTeamPaid2RefundFail，更新组队记录(退单)失败 {} {}", tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getOrderId());
                throw new AppException(ResponseCode.UPDATE_ZERO);
            }
        }

        // 本地消息任务表
        NotifyTask notifyTask = new NotifyTask();
        notifyTask.setActivityId(tradeRefundOrderEntity.getActivityId());
        notifyTask.setTeamId(tradeRefundOrderEntity.getTeamId());
        notifyTask.setNotifyCategory(TaskNotifyCategoryVO.TRADE_PAID_TEAM2REFUND.getCode());
        notifyTask.setNotifyType(NotifyTypeVO.MQ.getCode());
        notifyTask.setNotifyMQ(topicTeamRefund);
        notifyTask.setNotifyCount(0);
        notifyTask.setNotifyStatus(0);
        notifyTask.setUuid(tradeRefundOrderEntity.getTeamId() + Constants.UNDERLINE + TaskNotifyCategoryVO.TRADE_PAID_TEAM2REFUND.getCode() + Constants.UNDERLINE + tradeRefundOrderEntity.getOrderId());

        notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
            put("type", RefundTypeVO.PAID_FORMED.getCode());
            put("userId", tradeRefundOrderEntity.getUserId());
            put("teamId", tradeRefundOrderEntity.getTeamId());
            put("orderId", tradeRefundOrderEntity.getOrderId());
            put("outTradeNo", tradeRefundOrderEntity.getOutTradeNo());
            put("activityId", tradeRefundOrderEntity.getActivityId());
        }}));

        notifyTaskMapper.saveNotifyTask(notifyTask);

        return NotifyTaskEntity.builder()
                .teamId(notifyTask.getTeamId())
                .notifyType(notifyTask.getNotifyType())
                .notifyMQ(notifyTask.getNotifyMQ())
                .notifyCount(notifyTask.getNotifyCount())
                .parameterJson(notifyTask.getParameterJson())
                .uuid(notifyTask.getUuid())
                .build();
    }

    @Override
    public void refund2AddRecovery(String recoveryTeamStockKey, String orderId) {
        // 如果恢复库存key为空，直接返回
        if (StrUtil.hasBlank(recoveryTeamStockKey,orderId)) {
            return;
        }

        // 使用orderId作为锁的key，避免同一订单重复恢复库存
        String lockKey = "refund_lock_" + orderId;

        // 尝试获取分布式锁，防止重复操作 30天过期
        Boolean lockAcquired = redisService.setNx(lockKey, 30 * 24 * 60 * 60 * 1000L, TimeUnit.MINUTES);

        if (!lockAcquired) {
            log.warn("订单 {} 恢复库存操作已在进行中，跳过重复操作", orderId);
            return;
        }

        try {
            // 在锁保护下执行库存恢复操作
            redisService.incr(recoveryTeamStockKey);
            log.info("订单 {} 恢复库存成功，恢复库存key: {}", orderId, recoveryTeamStockKey);
        } catch (Exception e) {
            log.error("订单 {} 恢复库存失败，恢复库存key: {}", orderId, recoveryTeamStockKey, e);
            // 如果抛异常则释放锁，允许MQ重新消费恢复库存
            redisService.remove(lockKey);
            throw e;
        }
    }

    @Override
    public List<UserGroupBuyOrderDetailEntity> queryTimeoutUnpaidOrderList() {
        List<GroupBuyOrderList> groupBuyOrderLists = groupBuyOrderListMapper.queryTimeoutUnpaidOrderList();
        if (null == groupBuyOrderLists || groupBuyOrderLists.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取所有teamId
        Set<String> teamIds = groupBuyOrderLists.stream()
                .map(GroupBuyOrderList::getTeamId)
                .collect(Collectors.toSet());

        // 查询团队信息
        List<GroupBuyOrder> groupBuyOrders = groupBuyOrderMapper.queryGroupBuyProgressByTeamIds(teamIds);
        if (null == groupBuyOrders || groupBuyOrders.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, GroupBuyOrder> groupBuyOrderMap = groupBuyOrders.stream()
                .collect(Collectors.toMap(GroupBuyOrder::getTeamId, order -> order));

        // 转换数据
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
}
