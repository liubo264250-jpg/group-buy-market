package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/8/1 21:34
 */
@Getter
@AllArgsConstructor
public enum NotifyTypeVO {
    HTTP("HTTP", "http"),
    MQ("MQ", "mq"),
    ;

    private final String code;
    private final String desc;

    private static final Map<String, NotifyTypeVO> CODE_MAP = new HashMap<>();

    static {
        for (NotifyTypeVO notifyTypeVO : values()) {
            CODE_MAP.put(notifyTypeVO.getCode(), notifyTypeVO);
        }
    }

    public static NotifyTypeVO getByCode(String code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        NotifyTypeVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
