package com.easyflow.mybatis.mapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.easyflow.engine.entity.FlowHisCommitTb;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author zou'jun
* @description 针对表【flow_his_commit_tb】的数据库操作Mapper
* @createDate 2024-01-27 12:02:51
* @Entity com.easyflow.bmp.mybatis.domain.FlowHisCommitTb
*/
public interface FlowHisCommitTbMapper extends BaseMapper<FlowHisCommitTb> {

    List<FlowHisCommitTb> selectAllByInstanceIdAndTaskNodeId(@Param("instanceId") Long instanceId, @Param("taskNodeId") String taskNodeId);

    List<FlowHisCommitTb> selectAllByInstanceId(@Param("instanceId") Long instanceId);

    FlowHisCommitTb selectOneByInstanceIdAndTaskNodeIdAndCreateId(@Param("instanceId") Long instanceId, @Param("taskNodeId") String taskNodeId, @Param("createId") String createId);

}




