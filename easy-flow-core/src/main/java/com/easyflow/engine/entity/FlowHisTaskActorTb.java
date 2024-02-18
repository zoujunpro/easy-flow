package com.easyflow.engine.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.ActorType;
import lombok.Data;

import java.io.Serializable;

/**
 * 历史任务参与者表
 *
 * @TableName flow_his_task_actor_tb
 */
@Data
@TableName(value ="flow_his_task_actor_tb")
public class FlowHisTaskActorTb implements Serializable {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 流程实例ID
     */
    private Long instanceId;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 参与者ID
     */
    private String actorId;

    /**
     * 参与者名称
     */
    private String actorName;

    /**
     * 参与者类型 0，用户 1，角色 2，部门
     */
    private Integer actorType;

    /**
     * 票签权重
     */
    private Integer weight;

    private String taskNodeId;

    private static final long serialVersionUID = 1L;

    public static FlowHisTaskActorTb ofFlowHisTask(FlowHisTaskTb flowHisTaskTb,FlowActor flowActor) {
        FlowHisTaskActorTb flowHisTaskActorTb = new FlowHisTaskActorTb();
        flowHisTaskActorTb.setTenantId(flowHisTaskTb.getTenantId());
        flowHisTaskActorTb.setInstanceId(flowHisTaskTb.getInstanceId());
        flowHisTaskActorTb.setActorId(flowActor.getCreateId());
        flowHisTaskActorTb.setActorName(flowActor.getCreateName());
        flowHisTaskActorTb.setTaskId(flowHisTaskTb.getId());
        flowHisTaskActorTb.setActorType(ActorType.use.value);
        flowHisTaskActorTb.setTaskNodeId(flowHisTaskActorTb.getTaskNodeId());
        return flowHisTaskActorTb;
    }

    public static FlowHisTaskActorTb ofFlowHisTask(FlowTaskActorTb flowTaskActorTb) {
        FlowHisTaskActorTb flowHisTaskActorTb = new FlowHisTaskActorTb();
        flowHisTaskActorTb.setTenantId(flowTaskActorTb.getTenantId());
        flowHisTaskActorTb.setInstanceId(flowTaskActorTb.getInstanceId());
        flowHisTaskActorTb.setTaskId(flowTaskActorTb.getId());
        flowHisTaskActorTb.setActorId(flowTaskActorTb.getActorId());
        flowHisTaskActorTb.setActorName(flowTaskActorTb.getActorName());
        flowHisTaskActorTb.setActorType(flowTaskActorTb.getActorType());
        flowHisTaskActorTb.setTaskNodeId(flowHisTaskActorTb.getTaskNodeId());
        return flowHisTaskActorTb;
    }

    public static FlowHisTaskActorTb ofFlowHisTask(FlowActor flowActor,Long taskId,Long instanceId,String taskNodeId) {
        FlowHisTaskActorTb flowHisTaskActorTb = new FlowHisTaskActorTb();
        flowHisTaskActorTb.setTenantId(flowActor.getTenantId());
        flowHisTaskActorTb.setInstanceId(instanceId);
        flowHisTaskActorTb.setTaskId(taskId);
        flowHisTaskActorTb.setActorId(flowActor.getCreateId());
        flowHisTaskActorTb.setActorName(flowActor.getCreateName());
        flowHisTaskActorTb.setActorType(ActorType.use.value);
        flowHisTaskActorTb.setTaskNodeId(taskNodeId);
        return flowHisTaskActorTb;
    }
}