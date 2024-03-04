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

    private FlowActor nextFlowActor;


    public Execution(EasyFlowContext easyFlowContext, FlowTaskTb flowTaskTb, Map<String, Object> args,  FlowInstanceTb flowInstanceTb, ProcessModel processModel, FlowActor nextFlowActor) {
        this.easyFlowContext = easyFlowContext;
        this.flowTaskTb = flowTaskTb;
        this.args = args;
        this.flowInstanceTb = flowInstanceTb;
        this.processModel = processModel;
        this.nextFlowActor = nextFlowActor;
    }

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

    public TaskActorProvider getTaskActorProvider() {
        return easyFlowContext.getTaskActorProvider();
    }

    public boolean endInstance(InstanceState instanceState) {
        List<FlowTaskTb> flowTaskTbList = easyFlowContext.getQueryService().getTasksByInstanceId(flowInstanceTb.getId());
        for (FlowTaskTb taskTb : flowTaskTbList) {
            easyFlowContext.getTaskService().complete(taskTb.getId(), this.flowActor,args,null);
        }
        /*
         * 结束当前流程实例
         */
       return easyFlowContext.getRuntimeService().complete(flowInstanceTb.getId(), instanceState);
    }


}
