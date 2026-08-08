package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/8/8 14:44
 */
@Getter
@AllArgsConstructor
public enum RefundTypeVO {

    UNPAID_UNLOCK("unpaid_unlock", "unpaid2RefundStrategy", "未支付，未成团") {
        @Override
        public boolean matches(GroupBuyTeamStatusVO groupBuyOrderEnumVO, TradeOrderStatusVO tradeOrderStatusEnumVO) {
            return GroupBuyTeamStatusVO.PROGRESS.equals(groupBuyOrderEnumVO) && TradeOrderStatusVO.CREATE.equals(tradeOrderStatusEnumVO);
        }
    },

    PAID_UNFORMED("paid_unformed", "paid2RefundStrategy", "已支付，未成团") {
        @Override
        public boolean matches(GroupBuyTeamStatusVO groupBuyOrderEnumVO, TradeOrderStatusVO tradeOrderStatusEnumVO) {
            return GroupBuyTeamStatusVO.PROGRESS.equals(groupBuyOrderEnumVO) && TradeOrderStatusVO.COMPLETE.equals(tradeOrderStatusEnumVO);
        }
    },

    PAID_FORMED("paid_formed", "paidTeam2RefundStrategy", "已支付，已成团") {
        @Override
        public boolean matches(GroupBuyTeamStatusVO groupBuyOrderEnumVO, TradeOrderStatusVO tradeOrderStatusEnumVO) {
            return GroupBuyTeamStatusVO.COMPLETE.equals(groupBuyOrderEnumVO) && TradeOrderStatusVO.COMPLETE.equals(tradeOrderStatusEnumVO);
        }
    },
    ;

    private String code;
    private String strategy;
    private String info;


    public abstract boolean matches(GroupBuyTeamStatusVO groupBuyOrderEnumVO, TradeOrderStatusVO tradeOrderStatusVO);

    /**
     * 根据状态组合获取对应的退款策略枚举
     */
    public static RefundTypeVO getRefundStrategy(GroupBuyTeamStatusVO groupBuyOrderEnumVO, TradeOrderStatusVO tradeOrderStatusEnumVO) {
        return Arrays.stream(values())
                .filter(refundType -> refundType.matches(groupBuyOrderEnumVO, tradeOrderStatusEnumVO))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("不支持的退款状态组合: groupBuyOrderStatus=" + groupBuyOrderEnumVO + ", tradeOrderStatus=" + tradeOrderStatusEnumVO));
    }

    private static final Map<String, RefundTypeVO> CODE_MAP = new HashMap<>();

    static {
        for (RefundTypeVO refundTypeVO : values()) {
            CODE_MAP.put(refundTypeVO.getCode(), refundTypeVO);
        }
    }
    public static RefundTypeVO getByCode(String code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        RefundTypeVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
