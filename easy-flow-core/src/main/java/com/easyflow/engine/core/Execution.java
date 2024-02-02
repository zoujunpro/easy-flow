package com.easyflow.engine.core;

import com.easyflow.engine.entity.FlowHisCommitTb;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.TaskState;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.model.ProcessModel;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class Execution {

    private EasyFlowContext easyFlowContext;

    private FlowTaskTb flowTaskTb;

    private Map<String, Object> args;

    private FlowActor flowActor;

    private FlowInstanceTb flowInstanceTb;

    private ProcessModel processModel;

    public Execution(FlowTaskTb flowTaskTb, Map<String, Object> args, FlowActor flowActor, FlowInstanceTb flowInstanceTb, EasyFlowContext easyFlowContext) {
        this.args = args;
        this.flowTaskTb = flowTaskTb;
        this.flowActor = flowActor;
        this.flowInstanceTb = flowInstanceTb;
        this.easyFlowContext = easyFlowContext;
    }

    public Execution(Map<String, Object> args, FlowActor flowActor, FlowInstanceTb flowInstanceTb, EasyFlowContext easyFlowContext) {
        this.args = args;
        this.flowActor = flowActor;
        this.flowInstanceTb = flowInstanceTb;
        this.easyFlowContext = easyFlowContext;
    }

    public Execution() {
    }

    public TaskActorProvider getTaskActorProvider() {
        return easyFlowContext.getTaskActorProvider();
    }

    public boolean endInstance(InstanceState instanceState) {
        List<FlowTaskTb> flowTaskTbList = easyFlowContext.getQueryService().getTasksByInstanceId(flowInstanceTb.getId());
        for (FlowTaskTb taskTb : flowTaskTbList) {
            easyFlowContext.getTaskService().complete(taskTb.getId(), this.flowActor, easyFlowContext);
        }
        /*
         * 结束当前流程实例
         */
        easyFlowContext.getRuntimeService().complete(flowInstanceTb.getId(), instanceState);

        return this.recordEndInstanceCommitLog();

    }

    public boolean recordCommitLog(Map<String, Object> message, TaskState status) {
        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowTaskTb, message, status);
        return easyFlowContext.getTaskService().recordFlowCommit(flowHisCommitTb);
    }

    public boolean recordEndInstanceCommitLog() {
        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(FlowActor.of(this.flowInstanceTb.getTenantId()), "流程结束", NodeType.over.getValue(), this.flowInstanceTb.getId(), TaskState.complete);
        return easyFlowContext.getTaskService().recordFlowCommit(flowHisCommitTb);
    }

    public Execution buildFlowActor(FlowActor flowActor) {
        this.flowActor = flowActor;
        return this;
    }
}
