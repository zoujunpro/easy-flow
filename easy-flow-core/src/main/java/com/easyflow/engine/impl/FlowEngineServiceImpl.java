package com.easyflow.engine.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowExtInstanceTb;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.PerformType;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.engine.util.Assert;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
public class FlowEngineServiceImpl implements FlowEngineService {

    /**
     * 配置对象
     */
    protected EasyFlowContext flowContext;

    @Override
    public FlowEngineService configure(EasyFlowContext config) {
        this.flowContext = config;
        return this;
    }

    @Override
    public EasyFlowContext getContext() {
        return this.flowContext;
    }

    @Override
    public Optional<FlowInstanceTb> startInstanceByProcessId(Long processId, FlowActor flowActor, Map<String, Object> args, Supplier<FlowInstanceTb> supplier) {
        FlowProcessTb processTb = this.getProcessService().getProcessById(processId);
        return startProcessInstance(processTb, flowActor, args, supplier);
    }

    @Override
    public Optional<FlowInstanceTb> startInstanceByProcessKey(String processKey, Integer version, FlowActor flowActor, Map<String, Object> args, Supplier<FlowInstanceTb> supplier) {
        FlowProcessTb processTb = this.getProcessService().getProcessByVersion(processKey, version);
        return startProcessInstance(processTb, flowActor, args, supplier);
    }

    @Override
    public boolean executeTask(Long instanceId, FlowActor flowActor, Map<String, Object> args) {
        FlowExtInstanceTb flowExtInstanceTb = getQueryService().getFlowExtInstanceByInstanceId(instanceId);
        Assert.notNull(flowExtInstanceTb, " FlowExtInstanceTb not have instanceId【" + instanceId + "】");
        Assert.notEmpty(flowExtInstanceTb.getModelContent(), " instanceId【" + instanceId + "】 not  have processModel");
        ProcessModel processModel = EasyFlowContext.fromJson(flowExtInstanceTb.getModelContent(), ProcessModel.class);
        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);
        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");
        for (FlowTaskTb flowTaskTb : flowTaskTbList) {
            if (getTaskActorProvider().isAllowed(processModel.getNode(flowTaskTb.getTaskNodeId()), flowActor)) {
                return execute(flowTaskTb, processModel, flowTaskTb.getTaskNodeId(), flowActor, args);
            }
        }
        return false;
    }

    private boolean execute(FlowTaskTb flowTaskTb, ProcessModel processModel, Long nodeId, FlowActor flowActor, Map<String, Object> args) {
        return execute(flowTaskTb, flowActor, args, execution -> {
            return processModel.executeModel(nodeId, execution);
        });
    }


    private boolean execute(FlowTaskTb flowTaskTb, FlowActor flowActor, Map<String, Object> args, Function<Execution, Boolean> executeNextStep) {
        if (args == null) {
            args = new HashMap<>();
        }
        getTaskService().complete(flowTaskTb.getId(), flowActor, args);
        PerformType performType = PerformType.get(flowTaskTb.getPerformType());
        //会签
        if (performType.equals(PerformType.countersign)) {
            //会签未完成，直接返回
            List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceIdAndTaskNodeId(flowTaskTb.getInstanceId(), flowTaskTb.getTaskNodeId());
            if (CollectionUtil.isNotEmpty(flowTaskTbList)) {
                return true;
            }
        }
        //或签
        if (performType.equals(PerformType.orSign)) {
            //或签，直接把其他节点完成
            Assert.isTrue(getTaskService().completeActiveTasksByInstanceId(flowTaskTb.getInstanceId(), flowActor), "orSign execute fail");
        }
        // 顺序签
        if (performType.equals(PerformType.sort)) {
            List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceIdAndTaskNodeId(flowTaskTb.getInstanceId(), flowTaskTb.getTaskNodeId());
            if (CollectionUtil.isNotEmpty(flowTaskTbList)) {
                return true;
            }
        }
        //办理流程
        if (performType.equals(PerformType.deal)) {
            //办理流程，和会签流程相同，必须全部人员办理，但无顺序要求
            List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceIdAndTaskNodeId(flowTaskTb.getInstanceId(), flowTaskTb.getTaskNodeId());
            if (CollectionUtil.isNotEmpty(flowTaskTbList)) {
                return true;
            }
        }
        //执行下一步
        return executeNextStep.apply(new Execution(this.flowContext, flowTaskTb, flowActor, getQueryService().getInstance(flowTaskTb.getInstanceId()), args));
    }


    private Optional<FlowInstanceTb> startProcessInstance(FlowProcessTb process, FlowActor flowActor, Map<String, Object> args, Supplier<FlowInstanceTb> supplier) {
        return process.executeStartModel(flowContext, args, flowActor, nodeModel -> {
            return flowContext.getRuntimeService().createInstance(process, flowActor, args, nodeModel.getNodeName(), supplier);
        });
    }
}
