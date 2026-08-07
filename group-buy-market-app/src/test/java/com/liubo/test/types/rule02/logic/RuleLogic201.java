package com.liubo.test.types.rule02.logic;

import cn.bugstack.wrench.design.framework.link.model2.handler.ILogicHandler;
import com.liubo.test.types.rule02.factory.Rule02TradeRuleFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 68
 * 2026/7/28 09:20
 */
@Slf4j
@Service
public class RuleLogic201 implements ILogicHandler<String, Rule02TradeRuleFactory.DynamicContext, XxxResponse> {
    @Override
    public XxxResponse apply(String requestParameter, Rule02TradeRuleFactory.DynamicContext dynamicContext) throws Exception {
        log.info("link model02 RuleLogic201");

        return next(requestParameter, dynamicContext);
    }
}
