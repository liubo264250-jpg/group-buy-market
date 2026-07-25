package com.liubo.domain.activity.model.valobj;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/25 11:36
 */
@Getter
@AllArgsConstructor
public enum MarketPlanVO {
    ZJ("ZJ", "直减"),
    MJ("MJ", "满减"),
    N("N", "N元购"),
    JK("JK", "折扣"),
    ;

    private final String code;
    private final String desc;

    private static final Map<String, MarketPlanVO> CODE_MAP = new HashMap<>();

    static {
        for (MarketPlanVO marketPlanVO : values()) {
            CODE_MAP.put(marketPlanVO.getCode(), marketPlanVO);
        }
    }

    /**
     * 根据 code 获取对应枚举
     *
     * @param code 枚举 code
     * @return 匹配的枚举
     * @throws IllegalArgumentException code 为空或找不到对应枚举时抛出
     */
    public static MarketPlanVO getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            throw new RuntimeException("code value is Empty!");
        }
        MarketPlanVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
