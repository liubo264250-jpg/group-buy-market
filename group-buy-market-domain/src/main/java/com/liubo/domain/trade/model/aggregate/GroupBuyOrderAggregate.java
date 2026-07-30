package com.liubo.domain.trade.model.aggregate;

import com.liubo.domain.trade.model.entity.PayActivityEntity;
import com.liubo.domain.trade.model.entity.PayDiscountEntity;
import com.liubo.domain.trade.model.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 68
 * 2026/7/27 08:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupBuyOrderAggregate {
    private UserEntity userEntity;
    private PayActivityEntity payActivityEntity;
    private PayDiscountEntity payDiscountEntity;
    private Integer userTakeOrderCount;
}
