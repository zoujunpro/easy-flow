package com.easyflow.engine.core;


import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.model.ProcessModel;
import lombok.Data;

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
        this.easyFlowContext=easyFlowContext;
    }

    public Execution( EasyFlowContext easyFlowContext, FlowTaskTb flowTaskTb, FlowActor flowActor, FlowInstanceTb flowInstanceTb, Map<String, Object> args) {
        this.args = args;
        this.flowActor = flowActor;
        this.flowInstanceTb = flowInstanceTb;
        this.easyFlowContext=easyFlowContext;
        this.flowTaskTb=flowTaskTb;
    }




    public Execution() {
    }

    public TaskActorProvider getTaskActorProvider() {
        return easyFlowContext.getTaskActorProvider();
    }

    public boolean endInstance(){
        return false;
    }
}
