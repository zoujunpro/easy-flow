package com.easyflow.mybatis.mapper;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.easyflow.engine.entity.FlowTaskTb;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author zou'jun
* @description 针对表【flow_task_tb(任务表)】的数据库操作Mapper
* @createDate 2024-01-27 12:02:51
* @Entity com.easyflow.bmp.mybatis.domain.FlowTaskTb
*/
public interface FlowTaskTbMapper extends BaseMapper<FlowTaskTb> {

    List<FlowTaskTb> selectAllByInstanceId(@Param("instanceId") Long instanceId);

    List<FlowTaskTb> selectAllByInstanceIdIn(@Param("instanceIdList") Collection<Long> instanceIdList);

    List<FlowTaskTb> selectAllByInstanceIdAndTaskNodeId(@Param("instanceId") Long instanceId, @Param("taskNodeId") String taskNodeId);

}




