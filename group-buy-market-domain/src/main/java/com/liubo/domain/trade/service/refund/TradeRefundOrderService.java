package com.liubo.domain.trade.service.refund;

import cn.bugstack.wrench.design.framework.link.model2.chain.BusinessLinkedList;
import com.liubo.domain.trade.model.entity.*;
import com.liubo.domain.trade.model.valobj.*;
import com.liubo.domain.trade.service.ITradeRefundOrderService;
import com.liubo.domain.trade.service.refund.business.IRefundOrderStrategy;
import com.liubo.domain.trade.service.refund.factory.TradeRefundOrderRuleFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author 68
 * 2026/8/8 13:03
 */
@Service
@Slf4j
public class TradeRefundOrderService implements ITradeRefundOrderService {

    private final Map<String, IRefundOrderStrategy> refundOrderStrategyMap;

    public TradeRefundOrderService(Map<String, IRefundOrderStrategy> refundOrderStrategyMap) {
        this.refundOrderStrategyMap = refundOrderStrategyMap;
    }

    @Resource
    private BusinessLinkedList<TradeRefundCommandEntity, TradeRefundOrderRuleFactory.TradeRefundOrderContext, TradeRefundBehaviorEntity> tradeRefundRuleFilter;

    @Override
    public TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity commandEntity) throws Exception {
        log.info("逆向流程，退单操作 userId:{} outTradeNo:{}", commandEntity.getUserId(), commandEntity.getOutTradeNo());
        return tradeRefundRuleFilter.apply(commandEntity, new TradeRefundOrderRuleFactory.TradeRefundOrderContext());
    }

    @Override
    public void restoreTeamLockStock(TeamRefundSuccessVO teamRefundSuccess) throws Exception {
        log.info("逆向流程，恢复锁单量 userId:{} activityId:{} teamId:{}", teamRefundSuccess.getUserId(), teamRefundSuccess.getActivityId(), teamRefundSuccess.getTeamId());
        String type = teamRefundSuccess.getType();

        // 根据枚举值获取对应的退单类型
        RefundTypeVO refundTypeVO = RefundTypeVO.getByCode(type);
        IRefundOrderStrategy refundOrderStrategy = refundOrderStrategyMap.get(refundTypeVO.getStrategy());

        // 逆向库存操作，恢复锁单量
        refundOrderStrategy.reverseStock(teamRefundSuccess);
    }
}
