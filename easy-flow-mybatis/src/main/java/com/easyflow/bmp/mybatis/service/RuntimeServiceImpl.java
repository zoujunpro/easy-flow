package com.easyflow.bmp.mybatis.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.easyflow.bmp.mybatis.mapper.FlowExtInstanceTbMapper;
import com.easyflow.bmp.mybatis.mapper.FlowHisCommitTbMapper;
import com.easyflow.bmp.mybatis.mapper.FlowHisInstanceTbMapper;
import com.easyflow.bmp.mybatis.mapper.FlowInstanceTbMapper;
import com.easyflow.engine.QueryService;
import com.easyflow.engine.RuntimeService;
import com.easyflow.engine.TaskService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.TaskState;
import com.easyflow.engine.model.NodeModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
public class RuntimeServiceImpl implements RuntimeService {

    private final FlowExtInstanceTbMapper flowExtInstanceTbMapper;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    private final QueryService queryService;

    private final TaskService taskService;

    private final FlowHisCommitTbMapper flowHisCommitTbMapper;

    public RuntimeServiceImpl(FlowExtInstanceTbMapper flowExtInstanceTbMapper, FlowInstanceTbMapper flowInstanceTbMapper, FlowHisInstanceTbMapper flowHisInstanceTbMapper, QueryService queryService, TaskService taskService, FlowHisCommitTbMapper flowHisCommitTbMapper) {
        this.flowExtInstanceTbMapper = flowExtInstanceTbMapper;
        this.flowInstanceTbMapper = flowInstanceTbMapper;
        this.flowHisInstanceTbMapper = flowHisInstanceTbMapper;
        this.queryService = queryService;
        this.taskService = taskService;
        this.flowHisCommitTbMapper = flowHisCommitTbMapper;
    }


    @Override
    public FlowInstanceTb createInstance(FlowProcessTb flowProcessTb, FlowActor flowActor, Map<String, Object> args, NodeModel nodeModel, Supplier<FlowInstanceTb> supplier) {
        FlowInstanceTb flowInstance = null;
        if (null != supplier) {
            flowInstance = supplier.get();
        }
        if (null == flowInstance) {
            flowInstance = new FlowInstanceTb();
        }
        flowInstance.setFlowCreator(flowActor);
        flowInstance.setLastUpdateName(null);
        flowInstance.setCurrentNodeName(nodeModel.getNodeName());
        flowInstance.setCurrentNodeId(nodeModel.getNodeId());
        flowInstance.setLastUpdateTime(null);
        flowInstance.setProcessId(flowProcessTb.getId());
        flowInstance.setCreateTime(DateUtil.date());
        flowInstance.setVariable(EasyFlowContext.toJson(args));
        saveInstance(flowInstance, flowProcessTb.getModelContent());
        return flowInstance;
    }


    public void saveInstance(FlowInstanceTb flowInstanceTb, String modelContent) {
        // 保存流程实例
        flowInstanceTbMapper.insert(flowInstanceTb);

        // 保存历史实例设置为活的状态
        FlowHisInstanceTb flowHisInstanceTb = FlowHisInstanceTb.of(flowInstanceTb, InstanceState.active);
        flowHisInstanceTbMapper.insert(flowHisInstanceTb);

        //保存扩展数据
        FlowExtInstanceTb flowExtInstanceTb = FlowExtInstanceTb.of(flowHisInstanceTb, modelContent);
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

        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(FlowActor.of(flowInstanceTb.getTenantId()), "结束", NodeType.over.getValue(), instanceId, TaskState.of(instanceState));
        flowHisCommitTbMapper.insert(flowHisCommitTb);
        return true;
    }

    @Override
    public boolean revoke(Long instanceId, FlowActor flowActor, Map<String, Object> args) {
        return forceComplete(instanceId, flowActor, args, InstanceState.revoke);
    }

    public boolean forceComplete(Long instanceId, FlowActor flowActor, Map<String, Object> args, InstanceState instanceState) {
        FlowInstanceTb flowInstanceTb = flowInstanceTbMapper.selectById(instanceId);
        Assert.notNull(flowInstanceTb, "instance is not active");
        List<FlowTaskTb> taskTbList = queryService.getTasksByInstanceId(instanceId);
        if (CollectionUtil.isNotEmpty(taskTbList)) {
            taskTbList.forEach(flowTaskTb -> {
                taskService.executeTask(flowTaskTb.getId(), flowActor, args, TaskState.of(instanceState));
            });
        }
        flowInstanceTbMapper.deleteById(instanceId);

        FlowHisInstanceTb flowHisInstanceTb = flowHisInstanceTbMapper.selectById(instanceId);
        flowHisInstanceTb.setId(instanceId);
        flowHisInstanceTb.setInstanceState(instanceState.getValue());
        flowHisInstanceTb.calculateDuration();
        flowHisInstanceTbMapper.updateById(flowHisInstanceTb);

        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(FlowActor.of(flowInstanceTb.getTenantId()), "结束", NodeType.over.getValue(), instanceId, TaskState.of(instanceState));
        flowHisCommitTbMapper.insert(flowHisCommitTb);

        return true;
    }


    @Override
    public boolean reject(Long instanceId, FlowActor flowActor, Map<String, Object> args) {
        return forceComplete(instanceId, flowActor, args, InstanceState.reject);
    }
}
