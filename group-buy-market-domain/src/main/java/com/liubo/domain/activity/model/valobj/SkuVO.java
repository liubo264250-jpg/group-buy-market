package com.liubo.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author 68
 * 2026/7/24 23:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkuVO {
    /**
     * 商品ID
     */
    private String goodsId;
    /**
     * 商品ID
     */
    private String goodsName;
    /**
     * 商品价格
     */
    private BigDecimal originalPrice;
}
