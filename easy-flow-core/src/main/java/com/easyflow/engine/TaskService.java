package com.easyflow.engine;

import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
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
    FlowTaskTb complete(Long taskId, FlowActor flowActor, Map<String, Object> args);

    /**
     * 完成任务(无参数)
     *
     * @param taskId
     * @param flowActor
     * @return
     */
    default FlowTaskTb complete(Long taskId, FlowActor flowActor) {
        return complete(taskId, flowActor, null);
    }

    /**
     * 根据任务ID驳回任务(带参数)
     *
     * @param taskId
     * @param flowActor
     * @param args
     * @return
     */
    FlowTaskTb rejectTask(Long taskId, FlowActor flowActor, Map<String, Object> args);

    /**
     * 根据任务ID驳回任务(不带参数)
     *
     * @param taskId
     * @param flowActor
     * @return
     */
    default FlowTaskTb rejectTask(Long taskId, FlowActor flowActor) {
        return rejectTask(taskId, flowActor);
    }

    List<FlowTaskTb> createTask(NodeModel nodeModel,Execution execution);

    boolean completeActiveTasksByInstanceId(Long instanceId,FlowActor flowActor);


}
