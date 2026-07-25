package com.liubo.api;

import com.liubo.api.response.Response;

/**
 * @author 68
 * 2026/7/25 19:33
 */
public interface IDCCService {
    Response<Boolean> updateConfig(String key, String value);
}
