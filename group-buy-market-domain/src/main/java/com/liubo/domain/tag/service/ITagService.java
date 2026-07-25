package com.liubo.domain.tag.service;

/**
 * @author 68
 * 2026/7/25 14:37
 */
public interface ITagService {
    /**
     * 执行标签批次任务
     * @param tagId
     * @param batchId
     */
    void execTagBatchJob(String tagId,String batchId);
}
