package com.easyflow.engine.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.ActorType;
import lombok.Data;

import java.io.Serializable;

/**
 * 任务参与者表
 * @TableName flow_task_actor_tb
 */
@Data
@TableName(value ="flow_task_actor_tb")
public class FlowTaskActorTb implements Serializable {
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

    public static FlowTaskActorTb ofFlowTask(FlowTaskTb flowTaskTb,FlowActor flowActor) {
        FlowTaskActorTb flowTaskActorTb = new FlowTaskActorTb();
        flowTaskActorTb.setTenantId(flowActor.getTenantId());
        flowTaskActorTb.setInstanceId(flowTaskTb.getInstanceId());
        flowTaskActorTb.setTaskId(flowTaskTb.getId());
        flowTaskActorTb.setActorId(flowActor.getCreateId());
        flowTaskActorTb.setActorName(flowActor.getCreateName());
        flowTaskActorTb.setActorType(ActorType.use.value);
        flowTaskActorTb.setTaskNodeId(flowTaskActorTb.getTaskNodeId());
        return flowTaskActorTb;
    }

    public static FlowTaskActorTb ofFlowTask(FlowActor flowActor,Long taskId,Long instanceId,String taskNodeId) {
        FlowTaskActorTb flowTaskActorTb = new FlowTaskActorTb();
        flowTaskActorTb.setTenantId(flowActor.getTenantId());
        flowTaskActorTb.setActorId(flowActor.getCreateId());
        flowTaskActorTb.setActorName(flowActor.getCreateName());
        flowTaskActorTb.setActorType(ActorType.use.value);
        flowTaskActorTb.setTaskId(taskId);
        flowTaskActorTb.setInstanceId(instanceId);
        flowTaskActorTb.setTaskNodeId(taskNodeId);
        return flowTaskActorTb;
    }


}