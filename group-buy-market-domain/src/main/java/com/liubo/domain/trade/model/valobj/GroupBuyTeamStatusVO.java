package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/30 09:35
 */
@Getter
@AllArgsConstructor
public enum GroupBuyTeamStatusVO {
    GROUP_BUYING(0, "拼单中"),
    SUCCESS(1, "完成"),
    FAIL(2, "失败"),
    ;

    private final Integer code;
    private final String desc;

    private static final Map<Integer, GroupBuyTeamStatusVO> CODE_MAP = new HashMap<>();

    static {
        for (GroupBuyTeamStatusVO groupBuyTeamStatusVO : values()) {
            CODE_MAP.put(groupBuyTeamStatusVO.getCode(), groupBuyTeamStatusVO);
        }
    }

    public static GroupBuyTeamStatusVO getByCode(Integer code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        GroupBuyTeamStatusVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
