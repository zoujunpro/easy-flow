package com.easyflow.engine.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.TaskState;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @TableName flow_his_commit_tb
 */
@Data
@TableName(value = "flow_his_commit_tb")
public class FlowHisCommitTb extends FlowEntity implements Serializable {

    /**
     * 主键ID
     */
    private Long id;
    /**
     * 类型
     */
    private Integer type;

    /**
     * 提交信息
     */
    private String message;


    /**
     * 流程实例ID
     */
    private Long instanceId;

    private Long taskId;

    private String taskName;

    private Integer status;

    private String taskNodeId;


    private static final long serialVersionUID = 1L;

    public static FlowHisCommitTb of(FlowActor flowActor, FlowTaskTb flowTaskTb, Map<String, Object> args, TaskState taskState) {
        FlowHisCommitTb flowHisCommitTb = new FlowHisCommitTb();
        flowHisCommitTb.setType(flowTaskTb.getTaskType());
        flowHisCommitTb.setMessage(EasyFlowContext.toJson(args));
        flowHisCommitTb.setInstanceId(flowTaskTb.getInstanceId());
        flowHisCommitTb.setTaskId(flowTaskTb.getId());
        flowHisCommitTb.setCreateTime(DateUtil.date());
        flowHisCommitTb.setTaskName(flowTaskTb.getTaskName());
        flowHisCommitTb.setFlowCreator(flowActor);
        flowHisCommitTb.setStatus(taskState.getValue());
        flowHisCommitTb.setTaskNodeId(flowTaskTb.getTaskNodeId());
        return flowHisCommitTb;
    }

    public static FlowHisCommitTb of(FlowActor flowActor, String taskName,String taskNodeId,Integer taskType,Long instanceId,TaskState taskState) {
        FlowHisCommitTb flowHisCommitTb = new FlowHisCommitTb();
        flowHisCommitTb.setType(taskType);
        flowHisCommitTb.setMessage(null);
        flowHisCommitTb.setInstanceId(instanceId);
        flowHisCommitTb.setTaskId(null);
        flowHisCommitTb.setCreateTime(DateUtil.date());
        flowHisCommitTb.setTaskName(taskName);
        flowHisCommitTb.setFlowCreator(flowActor);
        flowHisCommitTb.setStatus(taskState.getValue());
        flowHisCommitTb.setTaskNodeId(taskNodeId);
        return flowHisCommitTb;
    }
}