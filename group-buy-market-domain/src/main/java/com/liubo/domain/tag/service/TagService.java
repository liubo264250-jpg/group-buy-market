package com.liubo.domain.tag.service;

import com.liubo.domain.tag.adapter.repository.ITagRepository;
import com.liubo.domain.tag.model.entity.CrowdTagsJobEntity;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 68
 * 2026/7/25 14:37
 */
@Slf4j
@Service
public class TagService implements ITagService {

    @Resource
    private ITagRepository repository;

    @Override
    public void execTagBatchJob(String tagId, String batchId) {
        log.info("人群标签批次任务 tagId:{} batchId:{}", tagId, batchId);
        // 查询批次任务
        CrowdTagsJobEntity crowdTagsJobEntity = repository.queryCrowdTagsJobEntity(tagId, batchId);
        // todo 采集用户数据
        // 数据写入记录
        List<String> userIdList = new ArrayList<String>() {{
            add("liubo");
            add("liubo1");
            add("liubo2");
            add("liubo3");
            add("liubo4");
            add("liubo5");
            add("liub6");
            add("liub7");
        }};
        // 新增人群标签
        for (String userId : userIdList) {
            repository.addCrowdTagsUserId(userId,tagId);
        }
        // 更新人群标签统计量
        repository.updateCrowdTagsStatistics(tagId, userIdList.size());
    }
}
