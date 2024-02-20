package com.easyflow.engine;

import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowHisCommitTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.EventType;
import com.easyflow.engine.enums.TaskState;
import com.easyflow.engine.model.NodeModel;

import java.util.List;
import java.util.Map;

public interface TaskService {
    /**
     * 完成任务
     *
     * @param taskId
     * @param flowActor
     * @param args
     * @return
     */
    boolean complete(Long taskId, FlowActor flowActor, Map<String, Object> args);

    /**
     * 完成任务(带参数)
     *
     * @param taskId
     * @param flowActor
     * @param args
     * @return
     */
    boolean executeTask(Long taskId, FlowActor flowActor, Map<String, Object> args, TaskState taskState, EventType eventType);


    /**
     * 根据任务ID驳回任务
     *
     * @param taskId
     * @param flowActor
     * @param args
     * @return
     */
    boolean rejectTask(Long taskId, FlowActor flowActor, Map<String, Object> args);


    List<FlowTaskTb> createTask(NodeModel nodeModel, Execution execution);

    boolean completeActiveTasksByInstanceId(Long instanceId, FlowActor flowActor);

}
