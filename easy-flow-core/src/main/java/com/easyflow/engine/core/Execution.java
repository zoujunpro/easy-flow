package com.easyflow.engine.core;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.entity.FlowHisTaskTb;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.enums.TaskState;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.model.ProcessModel;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
public class Execution {

    private EasyFlowContext easyFlowContext;

    private FlowTaskTb flowTaskTb;

    private Map<String, Object> args;

    private FlowActor flowActor;

    private FlowInstanceTb flowInstanceTb;

    private ProcessModel processModel;

    private FlowActor nextFlowActor;


    public Execution(EasyFlowContext easyFlowContext, FlowTaskTb flowTaskTb, Map<String, Object> args, FlowInstanceTb flowInstanceTb, ProcessModel processModel, FlowActor nextFlowActor) {
        this.easyFlowContext = easyFlowContext;
        this.flowTaskTb = flowTaskTb;
        this.args = args;
        this.flowInstanceTb = flowInstanceTb;
        this.processModel = processModel;
        this.nextFlowActor = nextFlowActor;
    }

    public Execution(FlowTaskTb flowTaskTb, Map<String, Object> args, FlowActor flowActor, FlowInstanceTb flowInstanceTb, ProcessModel processModel,EasyFlowContext easyFlowContext) {
        this.args = args;
        this.flowTaskTb = flowTaskTb;
        this.flowActor = flowActor;
        this.flowInstanceTb = flowInstanceTb;
        this.easyFlowContext = easyFlowContext;
        this.processModel=processModel;
    }

    public Execution(Map<String, Object> args, FlowActor flowActor, FlowInstanceTb flowInstanceTb,ProcessModel processModel, EasyFlowContext easyFlowContext) {
        this.args = args;
        this.flowActor = flowActor;
        this.flowInstanceTb = flowInstanceTb;
        this.easyFlowContext = easyFlowContext;
        this.processModel=processModel;
    }

    public TaskActorProvider getTaskActorProvider() {
        return easyFlowContext.getTaskActorProvider();
    }

    public boolean endInstance() {
        List<FlowTaskTb> flowTaskTbList = easyFlowContext.getQueryService().getTasksByInstanceId(flowInstanceTb.getId());
        for (FlowTaskTb taskTb : flowTaskTbList) {
            easyFlowContext.getTaskService().complete(taskTb.getId(), this.flowActor, args, null);
        }
        //判断历史人任务中是否有直接拒绝的任务
        List<FlowHisTaskTb> flowHisTaskTbList = easyFlowContext.getQueryService().getHisTaskByInstanceId(flowInstanceTb.getId());
        flowHisTaskTbList = flowHisTaskTbList.stream().filter(flowHisTaskTb -> flowHisTaskTb.getTaskState() == TaskState.reject.getValue()).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(flowHisTaskTbList)) {
            /*
             * 结束当前流程实例( 任务自动拒绝)
             */
            return easyFlowContext.getRuntimeService().complete(flowInstanceTb.getId(), InstanceState.reject);
        } else {
            /*
             * 结束当前流程实例（任务正常完成）
             */
            return easyFlowContext.getRuntimeService().complete(flowInstanceTb.getId(), InstanceState.completed);
        }

    }


}
