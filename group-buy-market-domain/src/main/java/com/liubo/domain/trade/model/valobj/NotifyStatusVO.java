package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/31 19:21
 */
@Getter
@AllArgsConstructor
public enum NotifyStatusVO {
    INIT(0, "初始"),
    COMPLETE(1, "完成"),
    RETRY(2, "重试"),
    FAIL(3, "失败"),
    ;
    private final Integer code;
    private final String desc;

    private static final Map<Integer, NotifyStatusVO> CODE_MAP = new HashMap<>();

    static {
        for (NotifyStatusVO notifyStatusVO : values()) {
            CODE_MAP.put(notifyStatusVO.getCode(), notifyStatusVO);
        }
    }

    public static NotifyStatusVO getByCode(Integer code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        NotifyStatusVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
