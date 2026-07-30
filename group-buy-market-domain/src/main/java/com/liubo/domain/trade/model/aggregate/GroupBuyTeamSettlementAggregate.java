package com.liubo.domain.trade.model.aggregate;

import com.liubo.domain.trade.model.entity.GroupBuyTeamEntity;
import com.liubo.domain.trade.model.entity.TradePaySuccessEntity;
import com.liubo.domain.trade.model.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 68
 * 2026/7/30 09:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupBuyTeamSettlementAggregate {
    private UserEntity userEntity;
    private GroupBuyTeamEntity groupBuyTeamEntity;
    private TradePaySuccessEntity tradePaySuccessEntity;
}
