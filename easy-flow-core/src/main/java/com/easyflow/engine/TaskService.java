package com.easyflow.engine;

import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowHisCommitTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.model.NodeModel;

import java.util.List;
import java.util.Map;

public interface TaskService {

    /**
     * 完成任务(带参数)
     *
     * @param taskId
     * @param flowActor
     * @param args
     * @return
     */
    FlowTaskTb complete(Long taskId, FlowActor flowActor, Map<String, Object> args, EasyFlowContext easyFlowContext);

    /**
     * 完成任务(无参数)
     *
     * @param taskId
     * @param flowActor
     * @return
     */
    default FlowTaskTb complete(Long taskId, FlowActor flowActor,EasyFlowContext easyFlowContext) {
        return complete(taskId, flowActor, null,easyFlowContext);
    }

    /**
     * 根据任务ID驳回任务(带参数)
     *
     * @param taskId
     * @param execution
     * @return
     */
    boolean rejectTask(Long taskId, Execution execution);



    List<FlowTaskTb> createTask(NodeModel nodeModel,Execution execution);

    boolean completeActiveTasksByInstanceId(Long instanceId,FlowActor flowActor);


    boolean recordFlowCommit(FlowHisCommitTb flowHisCommitTb);


}
