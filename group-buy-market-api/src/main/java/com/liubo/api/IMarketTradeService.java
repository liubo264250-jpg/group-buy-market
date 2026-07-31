package com.liubo.api;

import com.liubo.api.dto.LockMarketPayOrderRequestDTO;
import com.liubo.api.dto.LockMarketPayOrderResponseDTO;
import com.liubo.api.dto.SettlementMarketPayOrderRequestDTO;
import com.liubo.api.dto.SettlementMarketPayOrderResponseDTO;
import com.liubo.api.response.Response;

/**
 * @author 68
 * 2026/7/27 08:13
 */
public interface IMarketTradeService {
    /**
     * 拼团交易营销锁单
     * @param request
     * @return
     */
    Response<LockMarketPayOrderResponseDTO> lockMarketPayOrder(LockMarketPayOrderRequestDTO request);
    Response<SettlementMarketPayOrderResponseDTO> settlementMarketPayOrder(SettlementMarketPayOrderRequestDTO request);
}
