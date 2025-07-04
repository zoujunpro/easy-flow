package com.easyflow.engine.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.*;
import com.easyflow.engine.exception.EasyFlowException;
import com.easyflow.engine.model.NodeActor;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.engine.model.SelfFlowActor;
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
    public Optional<FlowInstanceTb> startInstanceByProcessId(Long processId, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier, String instanceName,String businessKey) {
        FlowProcessTb processTb = this.getProcessService().getProcessById(processId);
        return startProcessInstance(processTb, flowActor, args, supplier, instanceName,businessKey);
    }

    @Override
    public Optional<FlowInstanceTb> startInstanceByProcessKey(String processKey, Integer version, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier, String instanceName,String businessKey) {
        FlowProcessTb processTb = this.getProcessService().getProcessByVersion(processKey, version);
        return startProcessInstance(processTb, flowActor, args, supplier, instanceName,businessKey);
    }

    @Override
    public boolean executeTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks) {

        FlowExtInstanceTb flowExtInstanceTb = getQueryService().getFlowExtInstanceByInstanceId(instanceId);

        Assert.notNull(flowExtInstanceTb, " FlowExtInstanceTb not have instanceId【" + instanceId + "】");

        Assert.notNull(flowExtInstanceTb.getModelContent(), " instanceId【" + instanceId + "】 not  have processModel");

        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowExtInstanceTb.getModelContent());

        return execute(instanceId, processModel, flowActor, args, remarks, (flowTaskTbList -> {

            PerformType performType = PerformType.get(flowTaskTbList.get(0).getPerformType());
            return findTask(flowActor, flowTaskTbList, performType);

        }));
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
                    return flowTaskTb;
                }
            }
        }
        return null;
    }

    @Override
    public boolean rejectTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks) {
        return rejectTask(instanceId, flowActor, args, remarks, flowTaskTbList -> {
            PerformType performType = PerformType.get(flowTaskTbList.get(0).getPerformType());
            return findTask(flowActor, flowTaskTbList, performType);
        });
    }

    @Override
    public List<NodeModel> findInstanceNodeModelList(Long instanceId, Map<String, Object> args) {
        FlowExtInstanceTb flowExtInstanceTb = getQueryService().getFlowExtInstanceByInstanceId(instanceId);
        FlowHisInstanceTb flowHisInstanceTb = getQueryService().getHistInstance(instanceId);
        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowExtInstanceTb.getModelContent());
        List<NodeModel> nodeModelList = processModel.findPreExecutionModel(args, this.flowContext);
        for (NodeModel nodeModel : nodeModelList) {
            if (NodeType.start.getValue() == nodeModel.getNodeType()) {
                nodeModel.getNodeActorList().clear();
                nodeModel.getNodeActorList().add(new NodeActor(flowHisInstanceTb.getCreateId(), flowHisInstanceTb.getCreateName()));
            } else if (NodeType.approve.getValue() == nodeModel.getNodeType() || NodeType.deal.getValue() == nodeModel.getNodeType() || NodeType.copy.getValue() == nodeModel.getNodeType()) {
                List<FlowActor> flowActorList = this.flowContext.getTaskActorProvider().getNodeActorUserList(nodeModel, flowHisInstanceTb.getCreateId(), processModel.getApproveAdmin());
                List<NodeActor> nodeActorList = flowActorList.stream().map(actor -> new NodeActor(actor.getCreateId(), actor.getCreateName())).collect(Collectors.toList());
                nodeModel.setNodeActorList(nodeActorList);
            }
        }
        return nodeModelList;
    }


    @Override
    public List<NodeModel> findProcessNodeModelList(Long processId, Map<String, Object> args, FlowActor flowActor) {
        FlowProcessTb flowProcessTb = getProcessService().getProcessById(processId);
        if (flowProcessTb == null) {
            return null;
        }
        ProcessModel processModel = EasyFlowContext.parseProcessModelNoBuildParent(flowProcessTb.getModelContent());
        List<NodeModel> nodeModelList = processModel.findPreExecutionModel(args, this.flowContext);
        for (NodeModel nodeModel : nodeModelList) {
            if (NodeType.start.getValue() == nodeModel.getNodeType()) {
                nodeModel.getNodeActorList().clear();
                nodeModel.getNodeActorList().add(new NodeActor(flowActor.getCreateId(), flowActor.getCreateName()));
            } else if (NodeType.approve.getValue() == nodeModel.getNodeType() || NodeType.deal.getValue() == nodeModel.getNodeType() || NodeType.copy.getValue() == nodeModel.getNodeType()) {
                List<FlowActor> flowActorList = this.flowContext.getTaskActorProvider().getNodeActorUserList(nodeModel, flowActor.getCreateId(), processModel.getApproveAdmin());
                List<NodeActor> nodeActorList = flowActorList.stream().map(actor -> new NodeActor(actor.getCreateId(), actor.getCreateName())).collect(Collectors.toList());
                nodeModel.setNodeActorList(nodeActorList);
            }
        }
        return nodeModelList;
    }

    @Override
    public List<String> findCanApplyList(Long processId) {
        FlowProcessTb flowProcessTb = getProcessService().getProcessById(processId);
        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowProcessTb.getModelContent());
        NodeModel rootNode = processModel.getNodeConfig();
        List<FlowActor> flowActorList = this.flowContext.getTaskActorProvider().getNodeActorUserList(rootNode, null, processModel.getApproveAdmin());
        return flowActorList.stream().map(FlowActor::getCreateId).collect(Collectors.toList());
    }

    @Override
    public boolean executeBack(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks) {
        return executeBack(instanceId, flowActor, args, remarks, flowTaskTbList -> {
            PerformType performType = PerformType.get(flowTaskTbList.get(0).getPerformType());
            return findTask(flowActor, flowTaskTbList, performType);
        });

    }

    private boolean executeBack(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks, Function<List<FlowTaskTb>, FlowTaskTb> function) {

        FlowHisInstanceTb flowHisInstanceTb = getQueryService().getHistInstance(instanceId);
        if (InstanceState.active.getValue() != flowHisInstanceTb.getInstanceState()) {
            throw new EasyFlowException(" the process is not active");
        }

        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);

        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");

        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);

        Assert.notNull(flowTaskTb, "no node of zhe instance to execute");

        if (NodeType.approve.getValue() != flowTaskTb.getTaskType()) {
            throw new EasyFlowException(" only approve node can return !");
        }
        FlowExtInstanceTb flowExtInstanceTb = getQueryService().getFlowExtInstanceByInstanceId(instanceId);
        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowExtInstanceTb.getModelContent());
        NodeModel currentNode = processModel.getNode(flowTaskTb.getTaskNodeId());
        NodeModel parentNode = currentNode.getParentNode();
        if (NodeType.deal.getValue() != parentNode.getNodeType()) {
            throw new EasyFlowException("only can return to  deal node");
        }

        boolean backResult = getRuntimeService().back(flowTaskTb, flowActor, remarks);
        if (backResult) {
            flowContext.createTask(parentNode, new Execution(args, flowActor, getQueryService().getInstance(instanceId), processModel, flowContext));
        }
        return true;

    }


    private boolean rejectTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks, Function<List<FlowTaskTb>, FlowTaskTb> function) {

        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);

        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");

        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);

        Assert.notNull(flowTaskTb, "no node of zhe instance to execute");

        return getRuntimeService().reject(instanceId, flowActor, remarks);

    }

    private boolean execute(Long instanceId, ProcessModel processModel, FlowActor flowActor, Map<String, Object> args, String remarks, Function<List<FlowTaskTb>, FlowTaskTb> function) {
        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);
        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");
        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);
        Assert.notNull(flowTaskTb, "no permission to execute node ");
        return execute(flowTaskTb, processModel, flowTaskTb.getTaskNodeId(), flowActor, args, remarks);
    }


    private boolean execute(FlowTaskTb flowTaskTb, ProcessModel processModel, String nodeId, FlowActor flowActor, Map<String, Object> args, String remarks) {
        return execute(flowTaskTb, processModel, nodeId, flowActor, args, remarks, execution -> {
            return processModel.executeModel(nodeId, execution);
        });
    }


    private boolean execute(FlowTaskTb flowTaskTb, ProcessModel processModel, String nodeId, FlowActor flowActor, Map<String, Object> args, String remarks, Function<Execution, Boolean> executeNextStep) {
        if (args == null) {
            args = new HashMap<>();
        }
        getTaskService().complete(flowTaskTb.getId(), flowActor, args, remarks);

        PerformType performType = PerformType.get(flowTaskTb.getPerformType());

        NodeModel currentNode = processModel.getNode(nodeId);

        FlowInstanceTb flowInstanceTb = getQueryService().getInstance(flowTaskTb.getInstanceId());

        if (performType.equals(PerformType.countersign)) {
            /**
             * 会签是否完成，如果未完成，则不进行下一步任务创建
             */
            List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceIdAndTaskNodeId(flowTaskTb.getInstanceId(), flowTaskTb.getTaskNodeId());
            if (CollectionUtil.isNotEmpty(flowTaskTbList)) {
                return true;
            }
        } else if (performType.equals(PerformType.sort)) {
            /**
             *  顺签，如果还有下一位审批人，则进行任务创建
             */
            List<FlowActor> flowActorList = getContext().getTaskActorProvider().getNodeActorUserList(currentNode, flowInstanceTb.getCreateId(), processModel.getApproveAdmin());

            if (CollectionUtil.isEmpty(flowActorList)) {
                throw new EasyFlowException("node user to execute");
            }

            boolean nextActorFlag = false;

            FlowActor nextFlowActor = null;

            for (FlowActor actor : flowActorList) {
                if (nextActorFlag) {
                    nextFlowActor = actor;
                }
                if (actor.getCreateId().equals(flowActor.getCreateId())) {
                    nextActorFlag = true;
                }
            }

            if (Objects.nonNull(nextFlowActor)) {
                Execution execution = new Execution(getContext(), flowTaskTb, args, flowInstanceTb, processModel, nextFlowActor);
                return getContext().createTask(currentNode, execution);
            }

        }
        //执行下一步
        return executeNextStep.apply(new Execution(flowTaskTb, args, flowActor, flowInstanceTb, processModel, this.flowContext));
    }


    private Optional<FlowInstanceTb> startProcessInstance(FlowProcessTb process, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier, String instanceName,String businessKey) {
        return process.executeStartModel(flowContext, args, flowActor, nodeModel -> {
            return flowContext.getRuntimeService().createInstance(process, flowActor, args, nodeModel, supplier, instanceName,businessKey);
        });
    }
}
