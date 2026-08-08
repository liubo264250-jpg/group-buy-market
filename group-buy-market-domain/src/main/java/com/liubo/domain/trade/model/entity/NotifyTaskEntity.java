package com.liubo.domain.trade.model.entity;

import com.liubo.domain.trade.model.valobj.NotifyStatusVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 68
 * 2026/7/31 19:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyTaskEntity {
    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 拼单组队ID
     */
    private String teamId;

    /**
     * 回调接口
     */
    private String notifyUrl;

    private String notifyCategory;
    /**
     * 回调次数
     */
    private Integer notifyCount;

    /**
     * 回调状态【0初始、1完成、2重试、3失败】
     */
    private NotifyStatusVO notifyStatus;

    /**
     * 参数对象
     */
    private String parameterJson;

    /**
     * 回调类型（HTTP、MQ
     */
    private String notifyType;

    private String uuid;
    /**
     * 回调类型（HTTP、MQ
     */
    private String notifyMQ;


    public String lockKey() {
        return "notify_job_lock_key_" + this.teamId;
    }
}
