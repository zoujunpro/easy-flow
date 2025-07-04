package com.easyflow.mybatis.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.easyflow.engine.QueryService;
import com.easyflow.engine.RuntimeService;
import com.easyflow.engine.TaskService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.EventType;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.enums.TaskState;
import com.easyflow.engine.exception.EasyFlowException;
import com.easyflow.engine.listener.InstanceListener;
import com.easyflow.engine.model.NodeActor;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.engine.model.SelfFlowActor;
import com.easyflow.mybatis.mapper.FlowExtInstanceTbMapper;
import com.easyflow.mybatis.mapper.FlowHisCommitTbMapper;
import com.easyflow.mybatis.mapper.FlowHisInstanceTbMapper;
import com.easyflow.mybatis.mapper.FlowInstanceTbMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
public class RuntimeServiceImpl implements RuntimeService {

    private final FlowExtInstanceTbMapper flowExtInstanceTbMapper;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    private final QueryService queryService;

    private final TaskService taskService;

    private final InstanceListener instanceListener;

    private final FlowHisCommitTbMapper flowHisCommitTbMapper;

    public RuntimeServiceImpl(FlowExtInstanceTbMapper flowExtInstanceTbMapper, FlowInstanceTbMapper flowInstanceTbMapper, FlowHisInstanceTbMapper flowHisInstanceTbMapper, QueryService queryService, TaskService taskService, InstanceListener instanceListener, FlowHisCommitTbMapper flowHisCommitTbMapper) {
        this.flowExtInstanceTbMapper = flowExtInstanceTbMapper;
        this.flowInstanceTbMapper = flowInstanceTbMapper;
        this.flowHisInstanceTbMapper = flowHisInstanceTbMapper;
        this.queryService = queryService;
        this.taskService = taskService;
        this.instanceListener = instanceListener;
        this.flowHisCommitTbMapper = flowHisCommitTbMapper;
    }


    @Override
    public FlowInstanceTb createInstance(FlowProcessTb flowProcessTb, FlowActor flowActor, Map<String, Object> args, NodeModel currentNodeModel, Supplier<List<SelfFlowActor>> supplier, String instanceName,String businessKey) {
        String modelContent = flowProcessTb.getModelContent();
        if (supplier != null) {
            List<SelfFlowActor> selfFlowActorList = supplier.get();
            if (CollectionUtil.isNotEmpty(selfFlowActorList)) {
                Map<String, List<NodeActor>> stringSelfFlowActorMap = selfFlowActorList.stream().collect(Collectors.toMap(SelfFlowActor::getNodeId, selfFlowActor -> selfFlowActor.getNodeActorList()));
                ProcessModel processModel = EasyFlowContext.parseProcessModelNoBuildParent(flowProcessTb.getModelContent());
                processModel.buildSelfFlowActor(stringSelfFlowActorMap, processModel.getNodeConfig());
                modelContent = EasyFlowContext.toJson(processModel);
            }
        }

        FlowInstanceTb flowInstance = new FlowInstanceTb();
        flowInstance.setFlowCreator(flowActor);
        flowInstance.setLastUpdateName(null);
        flowInstance.setCurrentNodeName(currentNodeModel.getNodeName());
        flowInstance.setCurrentNodeId(currentNodeModel.getNodeId());
        flowInstance.setInstanceName(instanceName);
        flowInstance.setLastUpdateTime(null);
        flowInstance.setProcessId(flowProcessTb.getId());
        flowInstance.setCreateTime(DateUtil.date());
        flowInstance.setVariable(EasyFlowContext.toJson(args));
        flowInstance.setBusinessKey(businessKey);
        saveInstance(flowInstance, modelContent);

        return flowInstance;
    }


    private void instanceNotify(EventType eventType, Supplier<FlowHisInstanceTb> supplier) {
        if (null != instanceListener) {
            instanceListener.notify(eventType, supplier);
        }
    }

    public void saveInstance(FlowInstanceTb flowInstanceTb, String modelContent) {
        // 保存流程实例
        flowInstanceTbMapper.insert(flowInstanceTb);

        // 保存历史实例设置为活的状态
        FlowHisInstanceTb flowHisInstanceTb = FlowHisInstanceTb.of(flowInstanceTb, InstanceState.active);
        flowHisInstanceTbMapper.insert(flowHisInstanceTb);

        //保存扩展数据
        FlowExtInstanceTb flowExtInstanceTb = FlowExtInstanceTb.of(flowHisInstanceTb, modelContent);

        // 流程实例监听器通知
        this.instanceNotify(EventType.create, () -> flowHisInstanceTb);
        flowExtInstanceTbMapper.insert(flowExtInstanceTb);
    }

    @Override
    public boolean complete(Long instanceId, InstanceState instanceState) {
        FlowInstanceTb flowInstanceTb = flowInstanceTbMapper.selectById(instanceId);
        Assert.notNull(flowInstanceTb, "instance not exist");
        flowInstanceTbMapper.deleteById(flowInstanceTb);
        FlowHisInstanceTb flowHisInstanceTb = flowHisInstanceTbMapper.selectById(instanceId);
        flowHisInstanceTb.setId(flowInstanceTb.getId());
        flowHisInstanceTb.setInstanceState(instanceState.getValue());
        flowHisInstanceTb.calculateDuration();
        flowHisInstanceTbMapper.updateById(flowHisInstanceTb);

        // 流程实例监听器通知
        this.instanceNotify(EventType.complete, () -> flowHisInstanceTbMapper.selectById(flowHisInstanceTb.getId()));
        return true;
    }

    @Override
    public boolean revoke(Long instanceId, FlowActor flowActor, String remarks) {
        List<FlowHisCommitTb> flowHisCommitTbList = flowHisCommitTbMapper.selectAllByInstanceId(instanceId);
        FlowHisInstanceTb flowHisInstanceTb = flowHisInstanceTbMapper.selectById(instanceId);
        if (InstanceState.active.getValue() != flowHisInstanceTb.getInstanceState()) {
            throw new EasyFlowException(" the process is not active,cannot be recalled");
        }
        if (CollectionUtil.isNotEmpty(flowHisCommitTbList) && flowHisCommitTbList.stream().map(FlowHisCommitTb::getCreateId).distinct().count() > 1) {
            throw new EasyFlowException("The process has been executed and cannot be recalled");
        }
        return forceComplete(instanceId, flowActor, InstanceState.revoke, EventType.revoke, remarks);
    }

    public boolean forceComplete(Long instanceId, FlowActor flowActor, InstanceState instanceState, EventType eventType, String remarks) {
        FlowInstanceTb flowInstanceTb = flowInstanceTbMapper.selectById(instanceId);
        Assert.notNull(flowInstanceTb, "instance is not active");
        List<FlowTaskTb> taskTbList = queryService.getTasksByInstanceId(instanceId);
        FlowHisTaskTb flowHisTaskTb = null;
        if (CollectionUtil.isNotEmpty(taskTbList)) {
            for (FlowTaskTb flowTaskTb : taskTbList) {
                flowHisTaskTb = taskService.moveTaskToHis(flowTaskTb, TaskState.of(instanceState));
            }
        }
        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowHisTaskTb, remarks, TaskState.of(instanceState));

        flowHisCommitTbMapper.insert(flowHisCommitTb);

        flowInstanceTbMapper.deleteById(instanceId);

        FlowHisInstanceTb flowHisInstanceTb = flowHisInstanceTbMapper.selectById(instanceId);
        flowHisInstanceTb.setId(instanceId);
        flowHisInstanceTb.setInstanceState(instanceState.getValue());
        flowHisInstanceTb.calculateDuration();
        flowHisInstanceTbMapper.updateById(flowHisInstanceTb);

        // 流程实例监听器通知
        this.instanceNotify(eventType, () -> flowHisInstanceTbMapper.selectById(flowHisInstanceTb.getId()));
        return true;
    }


    @Override
    public boolean reject(Long instanceId, FlowActor flowActor, String remarks) {
        return forceComplete(instanceId, flowActor, InstanceState.reject, EventType.reject, remarks);
    }

    @Override
    public boolean back(FlowTaskTb currentFlowTaskTb, FlowActor flowActor, String remarks) {
        //当前步骤完成
        FlowHisTaskTb flowHisTaskTb = taskService.moveTaskToHis(currentFlowTaskTb, TaskState.back);
        //记录操作日志
        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowHisTaskTb, remarks, TaskState.back);
        flowHisCommitTbMapper.insert(flowHisCommitTb);
        return true;
    }


}
