package com.easyflow.engine.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.PerformType;
import com.easyflow.engine.model.ProcessModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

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
        Assert.notNull(flowExtInstanceTb.getModelContent(), " instanceId【" + instanceId + "】 not  have processModel");
        ProcessModel processModel = EasyFlowContext.fromJson(flowExtInstanceTb.getModelContent(), ProcessModel.class);
        return execute(instanceId, processModel, flowActor, args, (flowTaskTbList -> {
            PerformType performType = PerformType.get(flowTaskTbList.get(0).getPerformType());
            return findTask(flowActor, flowTaskTbList, performType);
        }
        ));
    }

    private FlowTaskTb findTask(FlowActor flowActor, List<FlowTaskTb> flowTaskTbList, PerformType performType) {
        flowTaskTbList = flowTaskTbList.stream().sorted(Comparator.comparing(FlowTaskTb::getSort)).collect(Collectors.toList());
        if (performType == PerformType.sort) {
            FlowTaskActorTb flowTaskActorTb = getQueryService().getActiveTaskActorByTaskId(flowTaskTbList.get(0).getId(), flowActor.getCreateId());
            if (flowTaskActorTb != null) {
                return flowTaskTbList.get(0);
            }
        } else if (performType == PerformType.orSign) {
            FlowTaskActorTb flowTaskActorTb = getQueryService().getActiveTaskActorByTaskId(flowTaskTbList.get(0).getId(), flowActor.getCreateId());
            if (flowTaskActorTb != null) {
                return flowTaskTbList.get(0);
            }
        } else if (performType == PerformType.countersign) {
            for (FlowTaskTb flowTaskTb : flowTaskTbList) {
                FlowTaskActorTb flowTaskActorTb = getQueryService().getActiveTaskActorByTaskId(flowTaskTb.getId(), flowActor.getCreateId());
                if (flowTaskActorTb != null) {
                    return flowTaskTbList.get(0);
                }
            }
        }
        return null;
    }

    @Override
    public boolean rejectTask(Long instanceId, FlowActor flowActor, Map<String, Object> args) {
        return rejectTask(instanceId, flowActor, args, flowTaskTbList -> {
            PerformType performType = PerformType.get(flowTaskTbList.get(0).getPerformType());
            return findTask(flowActor, flowTaskTbList, performType);
        });
    }

    @Override
    public boolean revokeTask(Long instanceId, FlowActor flowActor, Map<String, Object> args) {
        //已经审批通过的不能撤销
        //还未审批的可以直接撤销
        //已经审批的撤销需要之前审批人同意
         return true;
    }




    private boolean rejectTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, Function<List<FlowTaskTb>, FlowTaskTb> function) {
        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);
        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");
        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);
        Assert.notNull(flowTaskTb, "no node of zhe instance to execute");
        FlowInstanceTb flowInstanceTb = getQueryService().getInstance(instanceId);
        getTaskService().rejectTask(flowTaskTb.getId(), new Execution(flowTaskTb, args, flowActor, flowInstanceTb, flowContext));
        return true;
    }

    private boolean execute(Long instanceId, ProcessModel processModel, FlowActor flowActor, Map<String, Object> args, Function<List<FlowTaskTb>, FlowTaskTb> function) {
        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);
        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");
        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);
        Assert.notNull(flowTaskTb, "no node of zhe instance to execute");
        return execute(flowTaskTb, processModel, flowTaskTb.getTaskNodeId(), flowActor, args);
    }


    private boolean execute(FlowTaskTb flowTaskTb, ProcessModel processModel, String nodeId, FlowActor flowActor, Map<String, Object> args) {
        return execute(flowTaskTb, flowActor, args, execution -> {
            return processModel.executeModel(nodeId, execution);
        });
    }


    private boolean execute(FlowTaskTb flowTaskTb, FlowActor flowActor, Map<String, Object> args, Function<Execution, Boolean> executeNextStep) {
        if (args == null) {
            args = new HashMap<>();
        }
        getTaskService().complete(flowTaskTb.getId(), flowActor, args,flowContext);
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
        //执行下一步
        return executeNextStep.apply(new Execution(flowTaskTb, args, flowActor, getQueryService().getInstance(flowTaskTb.getInstanceId()), this.flowContext));
    }


    private Optional<FlowInstanceTb> startProcessInstance(FlowProcessTb process, FlowActor flowActor, Map<String, Object> args, Supplier<FlowInstanceTb> supplier) {
        return process.executeStartModel(flowContext, args, flowActor, nodeModel -> {
            return flowContext.getRuntimeService().createInstance(process, flowActor, args, nodeModel, supplier);
        });
    }
}
