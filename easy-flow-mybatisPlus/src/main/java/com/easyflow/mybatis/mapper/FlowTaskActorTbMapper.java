package com.easyflow.mybatis.mapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.easyflow.engine.entity.FlowTaskActorTb;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author zou'jun
* @description 针对表【flow_task_actor_tb(任务参与者表)】的数据库操作Mapper
* @createDate 2024-01-27 12:02:51
* @Entity com.easyflow.bmp.mybatis.domain.FlowTaskActorTb
*/
public interface FlowTaskActorTbMapper extends BaseMapper<FlowTaskActorTb> {

    List<FlowTaskActorTb> selectAllByTaskId(@Param("taskId") Long taskId);

    FlowTaskActorTb selectOneByInstanceIdAndActorTypeAndActorId(@Param("instanceId") Long instanceId, @Param("actorType") Integer actorType, @Param("actorId") String actorId);

    List<FlowTaskActorTb> selectAllByInstanceIdAndActorType(@Param("instanceId") Long instanceId, @Param("actorType") Integer actorType);
    FlowTaskActorTb selectOneByTaskIdAndActorIdAndActorType(@Param("taskId") Long taskId, @Param("actorId") String actorId, @Param("actorType") Integer actorType);
}




