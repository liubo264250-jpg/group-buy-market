package com.liubo.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 68
 * 2026/7/31 20:35
 */
@Getter
@AllArgsConstructor
public enum NotifyTaskHTTPVO {
    SUCCESS("success", "成功"),
    ERROR("error", "失败"),
    NULL(null, "空执行"),

    ;
    private final String code;
    private final String desc;

    private static final Map<String, NotifyTaskHTTPVO> CODE_MAP = new HashMap<>();

    static {
        for (NotifyTaskHTTPVO notifyTaskHTTPVO : values()) {
            CODE_MAP.put(notifyTaskHTTPVO.getCode(), notifyTaskHTTPVO);
        }
    }

    public static NotifyTaskHTTPVO getByCode(String code) {
        if (null == code) {
            throw new RuntimeException("code value is Empty!");
        }
        NotifyTaskHTTPVO result = CODE_MAP.get(code);
        if (result == null) {
            throw new RuntimeException("code value " + code + " not exist!");
        }
        return result;
    }
}
