package com.easyflow.engine.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.dto.NodePreviewDTO;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.PerformType;
import com.easyflow.engine.exception.EasyFlowException;
import com.easyflow.engine.model.NodeActor;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.engine.model.SelfFlowActor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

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
    public Optional<FlowInstanceTb> startInstanceByProcessId(Long processId, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier) {
        FlowProcessTb processTb = this.getProcessService().getProcessById(processId);
        return startProcessInstance(processTb, flowActor, args, supplier);
    }

    @Override
    public Optional<FlowInstanceTb> startInstanceByProcessKey(String processKey, Integer version, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier) {
        FlowProcessTb processTb = this.getProcessService().getProcessByVersion(processKey, version);
        return startProcessInstance(processTb, flowActor, args, supplier);
    }

    @Override
    public boolean executeTask(Long instanceId, FlowActor flowActor, Map<String, Object> args) {
        FlowExtInstanceTb flowExtInstanceTb = getQueryService().getFlowExtInstanceByInstanceId(instanceId);
        Assert.notNull(flowExtInstanceTb, " FlowExtInstanceTb not have instanceId【" + instanceId + "】");
        Assert.notNull(flowExtInstanceTb.getModelContent(), " instanceId【" + instanceId + "】 not  have processModel");
        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowExtInstanceTb.getModelContent());
        return execute(instanceId, processModel, flowActor, args, (flowTaskTbList -> {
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
    public List<NodeModel> findProcessNodeModelList(Long processId, Map<String, Object> args, FlowActor flowActor) {
        FlowProcessTb flowProcessTb = getProcessService().getProcessById(processId);
        if (flowProcessTb == null) {
            return null;
        }
        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowProcessTb.getModelContent());
        List<NodeModel> nodeModelList = processModel.findPreExecutionModel(args, this.flowContext);
        for (NodeModel nodeModel : nodeModelList) {
            if (NodeType.start.getValue() == nodeModel.getNodeType()) {
                nodeModel.getNodeActorList().clear();
                nodeModel.getNodeActorList().add(new NodeActor(flowActor.getCreateId(), flowActor.getCreateName()));
            } else if (NodeType.approve.getValue() == nodeModel.getNodeType() || NodeType.deal.getValue() == nodeModel.getNodeType()||NodeType.copy.getValue() == nodeModel.getNodeType()) {
                List<FlowActor> flowActorList = this.flowContext.getTaskActorProvider().getNodeActorUserList(nodeModel, flowActor.getCreateId());
                List<NodeActor> nodeActorList = flowActorList.stream().map(actor -> new NodeActor(actor.getCreateId(), actor.getCreateName())).collect(Collectors.toList());
                nodeModel.setNodeActorList(nodeActorList);
            }
        }
        return nodeModelList;
    }

    @Override
    public List<NodePreviewDTO> findPerActorFlowFromProcessModel(Long instanceId, Map<String, Object> args) {

        List<NodePreviewDTO> nodePreviewDTOList = new ArrayList<>();

        FlowExtInstanceTb flowExtInstanceTb = getQueryService().getFlowExtInstanceByInstanceId(instanceId);

        FlowHisInstanceTb flowHisInstanceTb = getQueryService().getHistInstance(instanceId);

        Assert.notNull(flowExtInstanceTb, "flowExtInstanceTb is null");

        ProcessModel processModel = EasyFlowContext.parseProcessModel(flowExtInstanceTb.getModelContent());

        List<NodeModel> nodeModelList = processModel.findPreExecutionModel(args, this.flowContext);

        for (NodeModel nodeModel : nodeModelList) {

            NodePreviewDTO nodePreviewDTO = NodePreviewDTO.of(nodeModel);

            if (NodeType.start.getValue() == nodeModel.getNodeType()) {

                Optional<FlowHisCommitTb> optionalFlowHisCommitTb = getQueryService().getFlowCommitTbByInstanceIdAndTaskNodeId(instanceId, nodeModel.getNodeId()).stream().findFirst();

                Assert.isTrue(optionalFlowHisCommitTb.isPresent(), "start node not commit user");

                FlowHisCommitTb commitTb = optionalFlowHisCommitTb.get();

                nodePreviewDTO.addNodeUser(commitTb.getCreateId(), commitTb.getCreateName(), commitTb.getCreateTime(), commitTb.getMessage(), commitTb.getCommitDesc(), commitTb.getCommitType());

            } else if (NodeType.approve.getValue() == nodeModel.getNodeType() || NodeType.deal.getValue() == nodeModel.getNodeType()) {

                List<FlowActor> flowActorList = this.flowContext.getTaskActorProvider().getNodeActorUserList(nodeModel, flowHisInstanceTb.getCreateId());

                if (CollectionUtil.isNotEmpty(flowActorList)) {

                    flowActorList.forEach(flowActor -> {

                        FlowHisCommitTb commitTb = getQueryService().getFlowCommitTbByInstanceIdAndTaskNodeIdAndCreateId(instanceId, nodeModel.getNodeId(), flowActor.getCreateId());

                        if (commitTb != null) {

                            nodePreviewDTO.addNodeUser(commitTb.getCreateId(), commitTb.getCreateName(), commitTb.getCreateTime(), commitTb.getMessage(), commitTb.getCommitDesc(), commitTb.getCommitType());

                        } else {

                            nodePreviewDTO.addNodeUser(flowActor.getCreateId(), flowActor.getCreateName(), null, null, null, null);
                        }
                    });
                }

            } else if (NodeType.copy.getValue() == nodeModel.getNodeType()) {

                List<FlowActor> flowActorList = this.flowContext.getTaskActorProvider().getNodeActorUserList(nodeModel, flowHisInstanceTb.getCreateId());

                Optional<FlowHisCommitTb> optionalFlowHisCommitTb = getQueryService().getFlowCommitTbByInstanceIdAndTaskNodeId(instanceId, nodeModel.getNodeId()).stream().findFirst();

                Integer type = optionalFlowHisCommitTb.isPresent() ? optionalFlowHisCommitTb.get().getCommitType() : null;

                String desc = optionalFlowHisCommitTb.isPresent() ? optionalFlowHisCommitTb.get().getCommitDesc() : null;

                if (CollectionUtil.isNotEmpty(flowActorList)) {

                    flowActorList.forEach(flowActor -> {
                        nodePreviewDTO.addNodeUser(flowActor.getCreateId(), flowActor.getCreateName(), null, null, desc, type);
                    });
                }


            }
            nodePreviewDTOList.add(nodePreviewDTO);
        }
        return nodePreviewDTOList;
    }


    private boolean rejectTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, Function<List<FlowTaskTb>, FlowTaskTb> function) {
        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);
        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");
        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);
        Assert.notNull(flowTaskTb, "no node of zhe instance to execute");
        getTaskService().rejectTask(flowTaskTb.getId(), flowActor, args);
        return getRuntimeService().reject(instanceId, flowActor, args);
    }

    private boolean execute(Long instanceId, ProcessModel processModel, FlowActor flowActor, Map<String, Object> args, Function<List<FlowTaskTb>, FlowTaskTb> function) {
        List<FlowTaskTb> flowTaskTbList = getQueryService().getTasksByInstanceId(instanceId);
        Assert.isTrue(CollectionUtil.isNotEmpty(flowTaskTbList), "the process instance not have executing task ");
        FlowTaskTb flowTaskTb = function.apply(flowTaskTbList);
        Assert.notNull(flowTaskTb, "no permission to execute node ");
        return execute(flowTaskTb, processModel, flowTaskTb.getTaskNodeId(), flowActor, args);
    }


    private boolean execute(FlowTaskTb flowTaskTb, ProcessModel processModel, String nodeId, FlowActor flowActor, Map<String, Object> args) {
        return execute(flowTaskTb, processModel, nodeId, flowActor, args, execution -> {
            return processModel.executeModel(nodeId, execution);
        });
    }


    private boolean execute(FlowTaskTb flowTaskTb, ProcessModel processModel, String nodeId, FlowActor flowActor, Map<String, Object> args, Function<Execution, Boolean> executeNextStep) {
        if (args == null) {
            args = new HashMap<>();
        }
        getTaskService().complete(flowTaskTb.getId(), flowActor, args);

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
            List<FlowActor> flowActorList = getContext().getTaskActorProvider().getNodeActorUserList(currentNode, flowInstanceTb.getCreateId());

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
                getContext().createTask(currentNode, execution);
            }

        }
        //执行下一步
        return executeNextStep.apply(new Execution(flowTaskTb, args, flowActor, flowInstanceTb, this.flowContext));
    }


    private Optional<FlowInstanceTb> startProcessInstance(FlowProcessTb process, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier) {
        return process.executeStartModel(flowContext, args, flowActor, nodeModel -> {
            return flowContext.getRuntimeService().createInstance(process, flowActor, args, nodeModel, supplier);
        });
    }
}
