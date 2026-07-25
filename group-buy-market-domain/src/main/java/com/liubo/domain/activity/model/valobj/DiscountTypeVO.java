package com.liubo.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/25 10:07
 */
@Getter
@AllArgsConstructor
public enum DiscountTypeVO {
    BASE(0, "base"),
    TAG(1, "tag"),
    ;

    private final Integer code;
    private final String desc;

    private static final Map<Integer, DiscountTypeVO> CODE_MAP = new HashMap<>();

    static {
        for (DiscountTypeVO discountTypeVO : values()) {
            CODE_MAP.put(discountTypeVO.getCode(), discountTypeVO);
        }
    }
    /**
     * 根据 code 获取对应枚举
     *
     * @param code 枚举 code
     * @return 匹配的枚举
     * @throws IllegalArgumentException code 为空或找不到对应枚举时抛出
     */
    public static DiscountTypeVO getByCode(Integer code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        DiscountTypeVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
