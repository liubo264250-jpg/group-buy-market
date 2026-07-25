package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.CrowdTagsDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author liubo
* @description 针对表【crowd_tags_detail(人群标签明细)】的数据库操作Mapper
* @createDate 2026-07-25 14:15:12
* @Entity com.liubo.infrastructure.dao.po.CrowdTagsDetail
*/
public interface CrowdTagsDetailMapper extends BaseMapper<CrowdTagsDetail> {

    void addCrowdTagsUserId(@Param("userId") String userId, @Param("tagId") String tagId);
}




