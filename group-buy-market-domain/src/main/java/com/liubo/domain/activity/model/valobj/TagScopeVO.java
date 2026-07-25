package com.liubo.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author 68
 * 2026/7/25 16:56
 */
@Getter
@AllArgsConstructor
public enum TagScopeVO {
    VISIBLE_RESTRICT("1", "可见限制"),
    JOIN_RESTRICT("2", "参与限制"),
    ;

    private final String code;
    private final String desc;

}
