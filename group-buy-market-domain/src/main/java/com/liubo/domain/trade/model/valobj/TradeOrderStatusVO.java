package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/27 08:30
 */
@Getter
@AllArgsConstructor
public enum TradeOrderStatusVO {
    CREATE(0, "初始创建"),
    COMPLETE(1, "消费完成"),
    CLOSE(2, "超时关单"),
    ;

    private final Integer code;
    private final String desc;

    private static final Map<Integer, TradeOrderStatusVO> CODE_MAP = new HashMap<>();

    static {
        for (TradeOrderStatusVO tradeOrderStatusVO : values()) {
            CODE_MAP.put(tradeOrderStatusVO.getCode(), tradeOrderStatusVO);
        }
    }

    public static TradeOrderStatusVO getByCode(Integer code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        TradeOrderStatusVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
