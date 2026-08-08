package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/29 09:24
 */
@Getter
@AllArgsConstructor
public enum GroupTypeVO {
    PROGRESS(0, "拼单中"),
    COMPLETE(1, "完成"),
    FAIL(2, "失败"),
    COMPLETE_FAIL(3, "完成-含退单"),
    ;

    private final Integer code;
    private final String desc;

    private static final Map<Integer, GroupTypeVO> CODE_MAP = new HashMap<>();

    static {
        for (GroupTypeVO groupTypeVO : values()) {
            CODE_MAP.put(groupTypeVO.getCode(), groupTypeVO);
        }
    }

    public static GroupTypeVO getByCode(Integer code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        GroupTypeVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
