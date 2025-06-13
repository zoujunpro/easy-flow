package com.easyflow.engine;

import com.easyflow.engine.entity.*;

import java.util.List;

public interface QueryService {
    /**
     * 根据流程实例ID获取流程实例对象
     *
     * @param instanceId 流程实例ID
     * @return Instance 流程实例对象
     */
    FlowInstanceTb getInstance(Long instanceId);

    /**
     * 根据流程实例ID获取历史流程实例对象
     *
     * @param hisInstanceId 历史流程实例ID
     * @return HistoryInstance 历史流程实例对象
     */
    FlowHisInstanceTb getHistInstance(Long hisInstanceId);

    /**
     * 根据任务ID获取任务信息
     *
     * @param taskId
     * @return
     */
    FlowTaskTb getTask(Long taskId);

    /**
     * 根据历史任务ID获取历史任务信息
     *
     * @param hisTaskId
     * @return
     */
    FlowHisTaskTb getHisTask(Long hisTaskId);

    /**
     * 根据流程实例获取历史任务
     *
     * @param instanceId
     * @return
     */
    List<FlowHisTaskTb> getHisTaskByInstanceId(Long instanceId);

    /**
     * 根据流程ID查询任务列表
     *
     * @param instanceId
     * @return
     */
    List<FlowTaskTb> getTasksByInstanceId(Long instanceId);


    List<FlowTaskTb> getTasksByInstanceIdAndTaskNodeId(Long instanceId, String taskNodeId);

    List<FlowTaskActorTb> getActiveTaskActorByInstanceId(Long instanceId);

    FlowTaskActorTb getActiveTaskActorByTaskId(Long taskId, String userId);

    List<FlowTaskActorTb> getActiveTaskActorByTaskId(Long taskId);

    FlowExtInstanceTb getFlowExtInstanceByInstanceId(Long instanceId);

    List<FlowHisCommitTb> getFlowCommitTbByInstanceIdAndTaskNodeId(Long instanceId, String taskNodeId);

    List<FlowHisCommitTb> getFlowCommitTbByInstanceId(Long instanceId);

    FlowHisCommitTb getFlowCommitTbByInstanceIdAndTaskNodeIdAndCreateId(Long instanceId, String taskNodeId, String createId);

    List<FlowTaskTb> findAllActiveTask();
    List<FlowTaskTb> getActiveTaskByInstanceIds(List<Long> instanceIdList);


}
