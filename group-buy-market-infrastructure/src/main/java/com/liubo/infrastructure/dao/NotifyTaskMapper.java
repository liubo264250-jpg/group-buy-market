package com.liubo.infrastructure.dao;

import com.liubo.infrastructure.dao.po.NotifyTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author liubo
* @description 针对表【notify_task】的数据库操作Mapper
* @createDate 2026-07-30 09:42:41
* @Entity com.liubo.infrastructure.dao.po.NotifyTask
*/
public interface NotifyTaskMapper extends BaseMapper<NotifyTask> {

    void saveNotifyTask(NotifyTask notifyTask);

    List<NotifyTask> queryUnExecutedNotifyTaskList(@Param("teamId") String teamId);

    int updateNotifyTaskStatus(@Param("teamId") String teamId, @Param("notifyStatus") Integer notifyStatus,@Param("uuid")String uuid);

}




