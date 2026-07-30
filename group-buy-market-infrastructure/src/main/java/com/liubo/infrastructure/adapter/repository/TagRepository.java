package com.liubo.infrastructure.adapter.repository;

import com.liubo.domain.tag.adapter.repository.ITagRepository;
import com.liubo.domain.tag.model.entity.CrowdTagsJobEntity;
import com.liubo.infrastructure.dao.CrowdTagsDetailMapper;
import com.liubo.infrastructure.dao.CrowdTagsJobMapper;
import com.liubo.infrastructure.dao.CrowdTagsMapper;
import com.liubo.infrastructure.redis.IRedisService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBitSet;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * @author 68
 * 2026/7/25 14:39
 */
@Repository
@Slf4j
public class TagRepository implements ITagRepository {

    @Resource
    private CrowdTagsJobMapper crowdTagsJobMapper;

    @Resource
    private CrowdTagsMapper crowdTagsMapper;

    @Resource
    private CrowdTagsDetailMapper crowdTagsDetailMapper;

    @Resource
    private IRedisService redisService;

    @Override
    public CrowdTagsJobEntity queryCrowdTagsJobEntity(String tagId, String batchId) {
        return crowdTagsJobMapper.queryCrowdTagsJob(tagId,batchId);
    }

    @Override
    public void addCrowdTagsUserId(String userId,String tagId) {
        try {
            crowdTagsDetailMapper.addCrowdTagsUserId(userId,tagId);
            RBitSet bitSet = redisService.getBitSet(tagId);
            bitSet.set(redisService.getIndexFromUserId(userId),true);
        } catch (DuplicateKeyException e) {
            log.error("addCrowdTagsUserId error:",e);
        }
    }

    @Override
    public void updateCrowdTagsStatistics(String tagId, int statistics) {
        crowdTagsMapper.updateCrowdTagsStatistics(tagId,statistics);
    }
}
