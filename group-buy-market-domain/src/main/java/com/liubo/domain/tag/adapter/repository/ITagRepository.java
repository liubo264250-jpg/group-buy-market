package com.liubo.domain.tag.adapter.repository;

import com.liubo.domain.tag.model.entity.CrowdTagsJobEntity;

/**
 * @author 68
 * 2026/7/25 14:38
 */
public interface ITagRepository {
    /**
     * 查询批次任务
     * @param tagId
     * @param batchId
     * @return
     */
    CrowdTagsJobEntity queryCrowdTagsJobEntity(String tagId, String batchId);

    /**
     * 添加人群标签明细
     * @param userId
     */
    void addCrowdTagsUserId(String userId,String tagId);

    /**
     * 更新人群标签统计量
     * @param tagId
     * @param statistics
     */
    void updateCrowdTagsStatistics(String tagId, int statistics);
}
