package com.liubo.api;

import com.liubo.api.dto.GoodsMarketRequestDTO;
import com.liubo.api.dto.GoodsMarketResponseDTO;
import com.liubo.api.response.Response;

/**
 * @author 68
 * 2026/7/31 22:22
 */
public interface IMarketIndexService {
    Response<GoodsMarketResponseDTO> queryGroupBuyMarketConfig(GoodsMarketRequestDTO goodsMarketRequestDTO);
}
