package com.liubo.domain.trade.service.task;

import com.alibaba.fastjson.JSON;
import com.liubo.domain.trade.adapter.port.ITradePort;
import com.liubo.domain.trade.adapter.repository.ITradeRepository;
import com.liubo.domain.trade.model.entity.NotifyTaskEntity;
import com.liubo.domain.trade.model.valobj.NotifyStatusVO;
import com.liubo.domain.trade.model.valobj.NotifyTaskHTTPVO;
import com.liubo.domain.trade.service.ITradeTaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 68
 * 2026/8/8 16:16
 */
@Service
@Slf4j
public class TradeTaskService implements ITradeTaskService {

    @Resource
    private ITradeRepository tradeRepository;

    @Resource
    private ITradePort tradePort;

    @Override
    public Map<String, Integer> execNotifyJob() throws Exception {
        log.info("拼团交易-执行结算通知任务");

        // 查询未执行任务
        List<NotifyTaskEntity> notifyTaskEntityList = tradeRepository.queryUnExecutedNotifyTaskList(null);

        return execNotifyJob(notifyTaskEntityList);
    }

    @Override
    public Map<String, Integer> execNotifyJob(String teamId) throws Exception {
        log.info("拼团交易-执行结算通知回调，指定 teamId:{}", teamId);

        // 查询未执行任务
        List<NotifyTaskEntity> notifyTaskEntityList = tradeRepository.queryUnExecutedNotifyTaskList(teamId);

        return execNotifyJob(notifyTaskEntityList);
    }

    @Override
    public Map<String, Integer> execNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception {
        log.info("拼团交易-执行结算通知回调，指定 teamId:{} notifyTaskEntity:{}", notifyTaskEntity.getTeamId(), JSON.toJSONString(notifyTaskEntity));
        return execNotifyJob(Collections.singletonList(notifyTaskEntity));
    }


    private Map<String, Integer> execNotifyJob(List<NotifyTaskEntity> notifyTaskEntityList) throws Exception {
        int successCount = 0, errorCount = 0, retryCount = 0;
        for (NotifyTaskEntity notifyTask : notifyTaskEntityList) {
            // 回调处理 success 成功，error 失败
            String response = tradePort.groupBuyNotify(notifyTask);

            // 更新状态判断&变更数据库表回调任务状态
            if (NotifyTaskHTTPVO.SUCCESS.getCode().equals(response)) {
                int updateCount = tradeRepository.updateNotifyTaskStatus(notifyTask.getTeamId(), NotifyStatusVO.COMPLETE,notifyTask.getUuid());
                if (1 == updateCount) {
                    successCount += 1;
                }
            } else if (NotifyTaskHTTPVO.ERROR.getCode().equals(response)) {
                if (notifyTask.getNotifyCount() < 5) {
                    int updateCount = tradeRepository.updateNotifyTaskStatus(notifyTask.getTeamId(), NotifyStatusVO.RETRY,notifyTask.getUuid());
                    if (1 == updateCount) {
                        retryCount += 1;
                    }
                } else {
                    int updateCount = tradeRepository.updateNotifyTaskStatus(notifyTask.getTeamId(), NotifyStatusVO.FAIL,notifyTask.getUuid());
                    if (1 == updateCount) {
                        errorCount += 1;
                    }
                }
            }
        }
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put("waitCount", notifyTaskEntityList.size());
        resultMap.put("successCount", successCount);
        resultMap.put("errorCount", errorCount);
        resultMap.put("retryCount", retryCount);

        return resultMap;
    }
}
