package com.easyflow.bmp.mybatis.mapper;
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
    List<FlowTaskActorTb> selectAllByInstanceId(@Param("instanceId") Long instanceId);

    List<FlowTaskActorTb> selectAllByInstanceIdAndTaskId(@Param("instanceId") Long instanceId, @Param("taskId") Long taskId);


}




