package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/29 09:09
 */
@Getter
@AllArgsConstructor
public enum ActivityStatusVO {
    CREATE(0, "创建"),
    EFFECTIVE(1, "生效"),
    OVERDUE(2, "过期"),
    ABANDONED(3, "废弃"),
    ;

    private final Integer code;
    private final String desc;

    private static final Map<Integer, ActivityStatusVO> CODE_MAP = new HashMap<>();

    static {
        for (ActivityStatusVO activityStatusVO : values()) {
            CODE_MAP.put(activityStatusVO.getCode(), activityStatusVO);
        }
    }

    public static ActivityStatusVO getByCode(Integer code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        ActivityStatusVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
