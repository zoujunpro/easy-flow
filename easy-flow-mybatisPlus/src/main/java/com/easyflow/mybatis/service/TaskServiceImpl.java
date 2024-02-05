package com.easyflow.mybatis.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.easyflow.engine.TaskService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.*;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.mybatis.mapper.*;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class TaskServiceImpl implements TaskService {

    private final FlowHisTaskTbMapper flowHisTaskTbMapper;

    private final FlowTaskTbMapper flowTaskTbMapper;

    private final FlowHisTaskActorTbMapper flowHisTaskActorTbMapper;

    private final FlowTaskActorTbMapper flowTaskActorTbMapper;

    private final FlowHisCommitTbMapper flowHisCommitTbMapper;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    public TaskServiceImpl(FlowHisTaskTbMapper flowHisTaskTbMapper,
                           FlowTaskTbMapper flowTaskTbMapper,
                           FlowHisTaskActorTbMapper flowHisTaskActorTbMapper,
                           FlowTaskActorTbMapper flowTaskActorTbMapper,
                           FlowHisCommitTbMapper flowHisCommitTbMapper, FlowInstanceTbMapper flowInstanceTbMapper, FlowHisInstanceTbMapper flowHisInstanceTbMapper) {
        this.flowHisTaskTbMapper = flowHisTaskTbMapper;
        this.flowTaskTbMapper = flowTaskTbMapper;
        this.flowHisTaskActorTbMapper = flowHisTaskActorTbMapper;
        this.flowTaskActorTbMapper = flowTaskActorTbMapper;
        this.flowHisCommitTbMapper = flowHisCommitTbMapper;
        this.flowInstanceTbMapper = flowInstanceTbMapper;
        this.flowHisInstanceTbMapper = flowHisInstanceTbMapper;
    }

    @Override
    public boolean complete(Long taskId, FlowActor flowActor, Map<String, Object> args) {
        return executeTask(taskId, flowActor, args, TaskState.complete);
    }

    @Override
    public boolean executeTask(Long taskId, FlowActor flowActor, Map<String, Object> args, TaskState taskState) {
        FlowTaskTb flowTaskTb = flowTaskTbMapper.selectById(taskId);
        Assert.notNull(flowTaskTb, "data error: flowTaskTb(taskId=" + taskId + ") not exit ");

        moveTaskToHis(flowTaskTb, flowActor, taskState);
        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowTaskTb, args, taskState);

        flowHisCommitTbMapper.insert(flowHisCommitTb);

        return true;
    }

    @Override
    public boolean rejectTask(Long taskId, FlowActor flowActor, Map<String, Object> args) {
        return executeTask(taskId, flowActor, args, TaskState.reject);
    }

    private boolean moveTaskToHis(FlowTaskTb flowTaskTb, FlowActor flowActor, TaskState taskState) {
        FlowHisTaskTb flowHisTaskTb = FlowHisTaskTb.of(flowTaskTb, taskState);
        flowHisTaskTb.setFlowCreator(flowActor);
        Assert.isTrue(flowHisTaskTbMapper.insert(flowHisTaskTb) == 1, "copy task（taskName=" + flowTaskTb.getTaskName() + "） to history task fail");
        List<FlowTaskActorTb> flowTaskActorTbList = flowTaskActorTbMapper.selectAllByTaskId(flowTaskTb.getId());
        if (CollectionUtil.isNotEmpty(flowTaskActorTbList)) {
            flowTaskActorTbList.forEach(flowTaskActorTb -> {
                FlowHisTaskActorTb flowHisTaskActorTb = FlowHisTaskActorTb.ofFlowHisTask(flowTaskActorTb);
                flowHisTaskActorTb.setTaskId(flowHisTaskTb.getId());
                Assert.isTrue(flowHisTaskActorTbMapper.insert(flowHisTaskActorTb) == 1, "copy taskActor to history taskActor fail");
                Assert.isTrue(flowTaskActorTbMapper.deleteById(flowTaskActorTb.getId()) == 1, "delete taskActor fail");
            });
            flowTaskActorTbMapper.deleteById(flowTaskTb.getId());
        }
        flowTaskTbMapper.deleteById(flowTaskTb.getId());
        return true;
    }


    @Override
    public List<FlowTaskTb> createTask(NodeModel nodeModel, Execution execution) {
        List<FlowTaskTb> list = new ArrayList<>();
        FlowTaskTb flowTaskTb = createTaskBase(nodeModel, execution);
        List<FlowActor> flowActorList = execution.getTaskActorProvider().getNodeActorUserList(nodeModel);
        // 处理流程任务
        Integer nodeType = nodeModel.getNodeType();
        //启动节点
        if (NodeType.start.getValue() == nodeType) {
            //直接完成当前节点，并执行下一节点节点
            list.addAll(this.saveTask(flowTaskTb, flowActorList, PerformType.start, execution));
            //执行下一个节点
            nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));
        } else if (NodeType.approve.getValue() == nodeType
                || NodeType.deal.getValue() == nodeType) {
            /*
             * 审批人
             */
            PerformType performType = PerformType.get(nodeModel.getExamineMode());
            Integer approveType = nodeModel.getApprovalType();
            if (ApprovalType.refuse.getValue().equals(approveType)) {
                rejectTask(flowTaskTb.getId(), execution.getFlowActor(), MapUtil.of("message", "系统自动拒绝"));
            } else {
                list.addAll(this.saveTask(flowTaskTb, flowActorList, performType, execution));
                if (ApprovalType.auto.getValue().equals(approveType)) {
                    nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));
                }
            }
        } else if (NodeType.copy.getValue() == nodeType) {
            list.addAll(this.saveTask(flowTaskTb, flowActorList, PerformType.copy, execution));
            //执行下一个节点
            nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));
        } else if (NodeType.condition.getValue() == nodeType) {
            /*
             * 3，条件审批
             */
            FlowTaskTb cloneTask = flowTaskTb.cloneTask(null);
            PerformType performType = PerformType.get(nodeModel.getExamineMode());
            list.addAll(this.saveTask(cloneTask, flowActorList, performType, execution));
        }
        // 更新当前执行节点信息，抄送节点除外
        if (NodeType.copy.getValue() != nodeType && NodeType.start.getValue() != nodeType) {
            this.updateCurrentNode(flowTaskTb);
        }

        return list;
    }

    /**
     * 更新当前执行节点信息
     *
     * @param flowTaskTb 当前所在执行任务
     */
    protected void updateCurrentNode(FlowTaskTb flowTaskTb) {
        FlowInstanceTb flowInstanceTb = new FlowInstanceTb();
        flowInstanceTb.setId(flowTaskTb.getInstanceId());
        flowInstanceTb.setCurrentNodeId(flowTaskTb.getTaskNodeId());
        flowInstanceTb.setCurrentNodeName(flowTaskTb.getTaskName());
        flowInstanceTb.setLastUpdateName(flowTaskTb.getCreateName());
        flowInstanceTb.setLastUpdateTime(DateUtil.date());
        flowInstanceTbMapper.updateById(flowInstanceTb);
        FlowHisInstanceTb flowHisInstanceTb = new FlowHisInstanceTb();
        flowHisInstanceTb.setId(flowTaskTb.getInstanceId());
        flowHisInstanceTb.setCurrentNodeId(flowTaskTb.getTaskNodeId());
        flowHisInstanceTb.setCurrentNodeName(flowTaskTb.getTaskName());
        flowHisInstanceTb.setLastUpdateName(flowTaskTb.getCreateName());
        flowHisInstanceTb.setLastUpdateTime(DateUtil.date());
        flowHisInstanceTbMapper.updateById(flowHisInstanceTb);
    }


    private static FlowTaskTb createTaskBase(NodeModel nodeModel, Execution execution) {
        FlowTaskTb flowTaskTb = new FlowTaskTb();
        flowTaskTb.setFlowCreator(execution.getFlowActor());
        flowTaskTb.setInstanceId(execution.getFlowInstanceTb().getId());
        flowTaskTb.setTaskNodeId(nodeModel.getNodeId());
        flowTaskTb.setParentTaskId(execution.getFlowTaskTb() == null ? 0L : execution.getFlowTaskTb().getId());
        flowTaskTb.setTaskName(nodeModel.getNodeName());
        flowTaskTb.setDisplayName(nodeModel.getNodeName());
        flowTaskTb.setCreateTime(DateUtil.date());
        flowTaskTb.setTaskType(nodeModel.getNodeType());
        flowTaskTb.setPerformType(null);
        flowTaskTb.setActionUrl(null);
        flowTaskTb.setVariable(null);
        flowTaskTb.setAssignorId(null);
        flowTaskTb.setAssignor(null);
        flowTaskTb.setRemindTime(null);
        flowTaskTb.setRemindRepeat(null);
        flowTaskTb.setSort(0);
        flowTaskTb.setApprovalType(nodeModel.getApprovalType());
        flowTaskTb.setTerm(nodeModel.getTerm());
        flowTaskTb.setTermMode(nodeModel.getTermMode());
        return flowTaskTb;
    }

    @Override
    public boolean completeActiveTasksByInstanceId(Long instanceId, FlowActor flowActor) {

        return false;
    }


    private List<FlowTaskTb> saveHisTask(FlowTaskTb flowTaskTb, TaskState taskState, Execution execution) {
        List<FlowTaskTb> flowTaskTbs = new ArrayList<>();
        FlowHisTaskTb flowHisTaskTb = FlowHisTaskTb.of(flowTaskTb, taskState);
        if (flowHisTaskTbMapper.insert(flowHisTaskTb) == 1) {
            FlowHisTaskActorTb flowHisTaskActorTb = FlowHisTaskActorTb.ofFlowHisTask(flowHisTaskTb);
            execution.setFlowTaskTb(flowHisTaskTb);
            flowHisTaskActorTbMapper.insert(flowHisTaskActorTb);
            flowTaskTbs.add(flowHisTaskTb);

            execution.setFlowTaskTb(flowHisTaskTb);
            //记录系统自动提交
            FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(FlowActor.of(flowTaskTb.getTenantId()), flowTaskTb, null, taskState);
            flowHisCommitTbMapper.insert(flowHisCommitTb);
        }
        return flowTaskTbs;
    }

    private List<FlowTaskTb> saveTask(FlowTaskTb flowTaskTb, List<FlowActor> flowActorList, PerformType performType, Execution execution) {
        List<FlowTaskTb> flowTaskTbs = new ArrayList<>();
        flowTaskTb.setPerformType(performType.getValue());
        Integer taskType = flowTaskTb.getTaskType();
        //如果是审批且是自动完成，则直接完成节点信息
        if (NodeType.approve.getValue().equals(taskType) && ApprovalType.auto.getValue() == flowTaskTb.getApprovalType()) {
            flowTaskTbs.addAll(saveHisTask(flowTaskTb, TaskState.complete, execution));
            return flowTaskTbs;
        }
        if (PerformType.start == performType) {
            //发起任务并直接完成
            flowTaskTbs.addAll(saveHisTask(flowTaskTb, TaskState.complete, execution));
        } else if (PerformType.sort == performType) {
            //按顺序依次审批，一个任务按顺序多个参与者依次添加
            flowActorList.forEach(flowActor -> {
                FlowTaskTb cloneTask = flowTaskTb.cloneTask(flowActor);
                cloneTask.setSort(cloneTask.getSort() + 1);
                flowTaskTbMapper.insert(cloneTask);
                FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(cloneTask);
                flowTaskActorTbMapper.insert(flowTaskActorTb);
                flowTaskTbs.add(cloneTask);
            });
        } else if (PerformType.countersign == performType) {
            //每个参与者生成一条任务 ,无顺序要有
            flowActorList.forEach(flowActor -> {
                FlowTaskTb cloneTask = flowTaskTb.cloneTask(flowActor);
                flowTaskTbMapper.insert(cloneTask);
                FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(cloneTask);
                flowTaskActorTbMapper.insert(flowTaskActorTb);
                flowTaskTbs.add(cloneTask);
            });
        } else if (PerformType.orSign == performType) {
            //生成一个任务，多个参与者
            flowTaskTbMapper.insert(flowTaskTb);
            flowActorList.forEach(flowActor -> {
                FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(flowActor, flowTaskTb.getId(), flowTaskTb.getInstanceId(),flowTaskTb.getTaskNodeId());
                flowTaskActorTbMapper.insert(flowTaskActorTb);
            });
            flowTaskTbs.add(flowTaskTb);
        } else if (PerformType.copy == performType) {
            FlowHisTaskTb flowHisTaskTb = FlowHisTaskTb.of(flowTaskTb, TaskState.complete);
            flowHisTaskTbMapper.insert(flowHisTaskTb);
            flowActorList.forEach(flowActor -> {
                FlowHisTaskActorTb flowTaskActorTb = FlowHisTaskActorTb.ofFlowHisTask(flowActor, flowHisTaskTb.getId(), flowHisTaskTb.getInstanceId(),flowHisTaskTb.getTaskNodeId());
                flowHisTaskActorTbMapper.insert(flowTaskActorTb);
            });
            execution.setFlowTaskTb(flowHisTaskTb);
            //记录提交记录
            FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(FlowActor.of(flowTaskTb.getTenantId()), flowTaskTb, MapUtil.of("copyUser", flowActorList), TaskState.complete);
            flowHisCommitTbMapper.insert(flowHisCommitTb);
            flowTaskTbs.add(flowHisTaskTb);
            // todo 执行通知人

        } else if (PerformType.unknown == performType) {
            // 未知参与类型
            flowTaskTb.setVariable(EasyFlowContext.toJson(execution.getArgs()));
            flowTaskTbMapper.insert(flowTaskTb);
            if (ObjectUtils.isNotEmpty(flowActorList)) {
                // 发起人保存参与者
                flowActorList.forEach(flowActor -> {
                    FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(flowActor, flowTaskTb.getId(), flowTaskTb.getInstanceId(),flowTaskTb.getTaskNodeId());
                    flowTaskActorTbMapper.insert(flowTaskActorTb);
                });
            }
            flowTaskTbs.add(flowTaskTb);
        }
        return flowTaskTbs;
    }


}
