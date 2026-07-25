package com.liubo.infrastructure.dao;

import com.liubo.domain.tag.model.entity.CrowdTagsJobEntity;
import com.liubo.infrastructure.dao.po.CrowdTagsJob;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【crowd_tags_job(人群标签任务)】的数据库操作Mapper
* @createDate 2026-07-25 14:15:12
* @Entity com.liubo.infrastructure.dao.po.CrowdTagsJob
*/
public interface CrowdTagsJobMapper extends BaseMapper<CrowdTagsJob> {

    CrowdTagsJobEntity queryCrowdTagsJob(@Param("tagId") String tagId, @Param("batchId") String batchId);
}




