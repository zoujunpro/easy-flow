package com.easyflow.mybatis.service;

import com.easyflow.engine.QueryService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.ActorType;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.mybatis.mapper.*;

import java.util.List;
import java.util.Map;

public class QueryServiceImpl implements QueryService {

    private final FlowTaskTbMapper flowTaskTbMapper;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisTaskTbMapper flowHisTaskTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    private final FlowTaskActorTbMapper flowTaskActorTbMapper;


    private final FlowExtInstanceTbMapper flowExtInstanceTbMapper;

    private final FlowHisCommitTbMapper flowHisCommitTbMapper;



    public QueryServiceImpl(FlowTaskTbMapper flowTaskTbMapper,
                            FlowInstanceTbMapper flowInstanceTbMapper,
                            FlowHisTaskTbMapper flowHisTaskTbMapper,
                            FlowHisInstanceTbMapper flowHisInstanceTbMapper,
                            FlowTaskActorTbMapper flowTaskActorTbMapper,
                            FlowHisTaskActorTbMapper flowHisTaskActorTbMapper, FlowExtInstanceTbMapper flowExtInstanceTbMapper, FlowHisCommitTbMapper flowHisCommitTbMapper) {
        this.flowTaskTbMapper = flowTaskTbMapper;
        this.flowInstanceTbMapper = flowInstanceTbMapper;
        this.flowHisTaskTbMapper = flowHisTaskTbMapper;
        this.flowHisInstanceTbMapper = flowHisInstanceTbMapper;
        this.flowTaskActorTbMapper = flowTaskActorTbMapper;
        this.flowExtInstanceTbMapper = flowExtInstanceTbMapper;
        this.flowHisCommitTbMapper = flowHisCommitTbMapper;
    }

    @Override
    public FlowInstanceTb getInstance(Long instanceId) {
        return flowInstanceTbMapper.selectById(instanceId);
    }

    @Override
    public FlowHisInstanceTb getHistInstance(Long hisInstanceId) {
        return flowHisInstanceTbMapper.selectById(hisInstanceId);
    }

    @Override
    public FlowTaskTb getTask(Long taskId) {
        return flowTaskTbMapper.selectById(taskId);
    }

    @Override
    public FlowHisTaskTb getHisTask(Long hisTaskId) {
        return flowHisTaskTbMapper.selectById(hisTaskId);
    }

    @Override
    public List<FlowHisTaskTb> getHisTaskByInstanceId(Long instanceId) {
        return flowHisTaskTbMapper.selectAllByInstanceId(instanceId);
    }

    @Override
    public List<FlowTaskTb> getTasksByInstanceId(Long instanceId) {
        return flowTaskTbMapper.selectAllByInstanceId(instanceId);
    }


    @Override
    public List<FlowTaskTb> getTasksByInstanceIdAndTaskNodeId(Long instanceId, String taskNodeId) {
        return flowTaskTbMapper.selectAllByInstanceIdAndTaskNodeId(instanceId, taskNodeId);
    }

    @Override
    public FlowTaskActorTb getActiveTaskActorByInstanceId(Long instanceId, String userId) {
        return flowTaskActorTbMapper.selectOneByInstanceIdAndActorTypeAndActorId(instanceId, ActorType.use.value, userId);
    }

    @Override
    public FlowTaskActorTb getActiveTaskActorByTaskId(Long taskId, String userId) {
        return flowTaskActorTbMapper.selectOneByTaskIdAndActorIdAndActorType(taskId, userId, ActorType.use.value);
    }

    @Override
    public List<FlowTaskActorTb> getActiveTaskActorByTaskId(Long taskId) {
        return flowTaskActorTbMapper.selectAllByTaskId(taskId);
    }


    @Override
    public FlowExtInstanceTb getFlowExtInstanceByInstanceId(Long instanceId) {
        return flowExtInstanceTbMapper.selectOneByInstanceId(instanceId);
    }

    @Override
    public List<FlowHisCommitTb> getFlowCommitTbByInstanceIdAndTaskNodeId(Long instanceId, String taskNodeId) {
        return flowHisCommitTbMapper.selectAllByInstanceIdAndTaskNodeId(instanceId, taskNodeId);
    }

    @Override
    public List<FlowHisCommitTb> getFlowCommitTbByInstanceId(Long instanceId) {
        return flowHisCommitTbMapper.selectAllByInstanceId(instanceId);
    }

    @Override
    public FlowHisCommitTb getFlowCommitTbByInstanceIdAndTaskNodeIdAndCreateId(Long instanceId, String taskNodeId, String createId) {

        return flowHisCommitTbMapper.selectOneByInstanceIdAndTaskNodeIdAndCreateId(instanceId, taskNodeId, createId);
    }


}
