package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.CrowdTags;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【crowd_tags(人群标签)】的数据库操作Mapper
* @createDate 2026-07-25 14:15:12
* @Entity com.liubo.infrastructure.dao.po.CrowdTags
*/
public interface CrowdTagsMapper extends BaseMapper<CrowdTags> {

    void updateCrowdTagsStatistics(@Param("tagId") String tagId, @Param("statistics") int statistics);
}




