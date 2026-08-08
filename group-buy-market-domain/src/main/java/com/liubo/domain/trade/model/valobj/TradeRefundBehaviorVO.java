package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/8/8 13:19
 */
@Getter
@AllArgsConstructor
public enum TradeRefundBehaviorVO {
    SUCCESS("success", "成功"),
    REPEAT("repeat", "重复"),
    FAIL("fail", "失败"),
    ;
    private final String code;
    private final String desc;

    private static final Map<String, TradeRefundBehaviorVO> CODE_MAP = new HashMap<>();

    static {
        for (TradeRefundBehaviorVO tradeRefundBehaviorVO : values()) {
            CODE_MAP.put(tradeRefundBehaviorVO.getCode(), tradeRefundBehaviorVO);
        }
    }

    public static TradeRefundBehaviorVO getByCode(String code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        TradeRefundBehaviorVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
