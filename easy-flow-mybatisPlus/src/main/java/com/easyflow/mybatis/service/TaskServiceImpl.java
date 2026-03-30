package com.easyflow.mybatis.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.easyflow.engine.TaskService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.*;
import com.easyflow.engine.enums.EventType;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.PerformType;
import com.easyflow.engine.enums.TaskState;
import com.easyflow.engine.listener.TaskListener;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.mybatis.mapper.*;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
public class TaskServiceImpl implements TaskService {

    private final FlowHisTaskTbMapper flowHisTaskTbMapper;

    private final FlowTaskTbMapper flowTaskTbMapper;

    private final FlowHisTaskActorTbMapper flowHisTaskActorTbMapper;

    private final FlowTaskActorTbMapper flowTaskActorTbMapper;

    private final FlowHisCommitTbMapper flowHisCommitTbMapper;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    private final TaskListener taskListener;

    public TaskServiceImpl(FlowHisTaskTbMapper flowHisTaskTbMapper,
                           FlowTaskTbMapper flowTaskTbMapper,
                           FlowHisTaskActorTbMapper flowHisTaskActorTbMapper,
                           FlowTaskActorTbMapper flowTaskActorTbMapper,
                           FlowHisCommitTbMapper flowHisCommitTbMapper,
                           FlowInstanceTbMapper flowInstanceTbMapper,
                           FlowHisInstanceTbMapper flowHisInstanceTbMapper,
                           TaskListener taskListener) {
        this.flowHisTaskTbMapper = flowHisTaskTbMapper;
        this.flowTaskTbMapper = flowTaskTbMapper;
        this.flowHisTaskActorTbMapper = flowHisTaskActorTbMapper;
        this.flowTaskActorTbMapper = flowTaskActorTbMapper;
        this.flowHisCommitTbMapper = flowHisCommitTbMapper;
        this.flowInstanceTbMapper = flowInstanceTbMapper;
        this.flowHisInstanceTbMapper = flowHisInstanceTbMapper;
        this.taskListener = taskListener;
    }

    @Override
    public boolean complete(Long taskId, FlowActor flowActor, Map<String, Object> args, String remarks) {
        return executeTask(taskId, flowActor, TaskState.complete, EventType.complete, remarks);
    }

    @Override
    public boolean executeTask(Long taskId, FlowActor flowActor, TaskState taskState, EventType eventType, String remarks) {

        FlowTaskTb flowTaskTb = flowTaskTbMapper.selectById(taskId);

        Assert.notNull(flowTaskTb, "data error: flowTaskTb(taskId=" + taskId + ") not exit ");

        FlowHisTaskTb flowHisTaskTb = moveTaskToHis(flowTaskTb, taskState);

        FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowHisTaskTb, remarks, taskState);

        flowHisCommitTbMapper.insert(flowHisCommitTb);

        taskNotify(eventType, () -> flowTaskTb);

        return true;
    }

    @Override
    public FlowHisTaskTb moveTaskToHis(FlowTaskTb flowTaskTb, TaskState taskState) {

        FlowHisTaskTb flowHisTaskTb = FlowHisTaskTb.of(flowTaskTb, taskState);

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

        return flowHisTaskTb;
    }


    @Override
    public List<FlowTaskTb> createTask(NodeModel nodeModel, Execution execution) {
        List<FlowTaskTb> list = new ArrayList<>();
        FlowTaskTb flowTaskTb = createTaskBase(nodeModel, execution);
        List<FlowActor> flowActorList = execution.getTaskActorProvider().getNodeActorUserList(nodeModel, execution.getFlowInstanceTb().getCreateId(), execution.getProcessModel().getApproveAdmin());
        // 处理流程任务
        int nodeType = nodeModel.getNodeType();

        if (NodeType.start.getValue() == nodeType) {
            /**
             * 启动节点，直接执行，进入下一节点
             */
            list.addAll(this.saveTask(flowTaskTb, flowActorList, PerformType.start, execution, null));
            execution.setFlowActor(FlowActor.of(flowTaskTb.getTenantId()));
            if (nodeModel.nextNode().isPresent()) {
                nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));
            } else {
                execution.endInstance();
            }
        } else if (NodeType.approve.getValue() == nodeType
                || NodeType.deal.getValue() == nodeType) {
            PerformType performType = PerformType.get(nodeModel.getExamineMode());
            if (CollectionUtil.isNotEmpty(flowActorList)) {
                //如果是审批节点且审批人只有一个，判断当前流程的审批人之前是否已经审批过，如果是无需重复审批
                if (NodeType.approve.getValue() == nodeType && flowActorList.size() == 1) {
                    List<FlowHisCommitTb> flowHisCommitTbList = flowHisCommitTbMapper.selectAllByInstanceId(flowTaskTb.getInstanceId());
                    List<String> hisApproveUserIdList = flowHisCommitTbList.stream().map(FlowHisCommitTb::getCreateId).collect(Collectors.toList());
                    if (hisApproveUserIdList.contains(flowActorList.get(0).getCreateId())) {
                        saveHisTask(flowTaskTb, TaskState.complete, flowActorList.get(0), execution);
                        execution.setFlowActor(FlowActor.of(flowTaskTb.getTenantId()));
                        nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));

                    } else {
                        list.addAll(this.saveTask(flowTaskTb, flowActorList, performType, execution, null));
                    }
                } else {
                    list.addAll(this.saveTask(flowTaskTb, flowActorList, performType, execution, null));
                }

            } else {
                /**
                 * 当审批人为空时
                 */
                Integer emptyApprovalDealType = nodeModel.getEmptyApprovalDealType();
                if (1 == emptyApprovalDealType) {
                    //直接完成当前节点
                    saveHisTask(flowTaskTb, TaskState.complete, FlowActor.of(flowTaskTb.getTenantId()), execution);
                    //执行下一个节点
                    execution.setFlowActor(FlowActor.of(flowTaskTb.getTenantId()));
                    nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));

                } else if (2 == emptyApprovalDealType) {
                    // 无审批人转指定人审批
                    list.addAll(this.saveTask(flowTaskTb, Arrays.asList(FlowActor.of(flowTaskTb.getTenantId(), nodeModel.getEmptyApprovalActor())), performType, execution, "无审批人，转指定人审批"));
                } else if (3 == emptyApprovalDealType) {
                    // 无审批人转审批管理员审批
                    list.addAll(this.saveTask(flowTaskTb, Arrays.asList(FlowActor.of(flowTaskTb.getTenantId(), execution.getProcessModel().getApproveAdmin())), performType, execution, "无审批人，转审批管理员审批"));
                }
            }

        } else if (NodeType.copy.getValue() == nodeType) {
            /**
             * 抄送节点
             */
            list.addAll(this.saveTask(flowTaskTb, flowActorList, PerformType.copy, execution, null));
            //消息抄送
            if (Objects.nonNull(execution.getEasyFlowContext().getDuplicateCopyHandler())) {
                //如果发起人也是抄送人，则去除
                FlowInstanceTb flowInstanceTb = flowInstanceTbMapper.selectById(flowTaskTb.getInstanceId());
                flowActorList = flowActorList.stream().filter(flowActor -> !flowActor.getCreateId().equals(flowInstanceTb.getCreateId())).collect(Collectors.toList());
                execution.getEasyFlowContext().getDuplicateCopyHandler().handle(flowActorList, flowTaskTb.getInstanceId(), execution.getFlowInstanceTb().getBusinessKey());
            }
            //执行下一个节点
            nodeModel.nextNode().ifPresent(nextNode -> nextNode.execute(execution));
        } else if (NodeType.condition.getValue() == nodeType) {
            /*
             * 条件审批
             */
            FlowTaskTb cloneTask = flowTaskTb.cloneTask();
            PerformType performType = PerformType.get(nodeModel.getExamineMode());
            list.addAll(this.saveTask(cloneTask, flowActorList, performType, execution, null));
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
        flowInstanceTb.setLastUpdateTime(DateUtil.date());
        flowInstanceTbMapper.updateById(flowInstanceTb);
        FlowHisInstanceTb flowHisInstanceTb = new FlowHisInstanceTb();
        flowHisInstanceTb.setId(flowTaskTb.getInstanceId());
        flowHisInstanceTb.setCurrentNodeId(flowTaskTb.getTaskNodeId());
        flowHisInstanceTb.setCurrentNodeName(flowTaskTb.getTaskName());
        flowHisInstanceTb.setLastUpdateTime(DateUtil.date());
        flowHisInstanceTbMapper.updateById(flowHisInstanceTb);
    }


    private static FlowTaskTb createTaskBase(NodeModel nodeModel, Execution execution) {
        FlowTaskTb flowTaskTb = new FlowTaskTb();
        flowTaskTb.setInstanceId(execution.getFlowInstanceTb().getId());
        flowTaskTb.setTaskNodeId(nodeModel.getNodeId());
        flowTaskTb.setCreateTime(DateUtil.date());
        flowTaskTb.setTenantId(execution.getFlowInstanceTb().getTenantId());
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
        flowTaskTb.setTerm(nodeModel.getTerm());
        flowTaskTb.setTermMode(nodeModel.getTermMode());
        return flowTaskTb;
    }


    private List<FlowTaskTb> saveHisTask(FlowTaskTb flowTaskTb, TaskState taskState, FlowActor flowActor, Execution execution) {
        List<FlowTaskTb> flowTaskTbs = new ArrayList<>();
        FlowHisTaskTb flowHisTaskTb = FlowHisTaskTb.of(flowTaskTb, taskState);
        if (flowHisTaskTbMapper.insert(flowHisTaskTb) == 1) {
            FlowHisTaskActorTb flowHisTaskActorTb = FlowHisTaskActorTb.ofFlowHisTask(flowHisTaskTb, flowActor);
            execution.setFlowTaskTb(flowHisTaskTb);
            flowHisTaskActorTbMapper.insert(flowHisTaskActorTb);
            flowTaskTbs.add(flowHisTaskTb);

            execution.setFlowTaskTb(flowHisTaskTb);
            //记录系统自动提交
            FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowHisTaskTb, null, taskState);
            flowHisCommitTbMapper.insert(flowHisCommitTb);

            taskNotify(EventType.complete, () -> flowHisTaskTb);
        }
        return flowTaskTbs;
    }

    private List<FlowTaskTb> saveTask(FlowTaskTb flowTaskTb, List<FlowActor> flowActorList, PerformType performType, Execution execution, String remarks) {
        List<FlowTaskTb> flowTaskTbs = new ArrayList<>();
        flowTaskTb.setPerformType(performType.getValue());

        if (PerformType.start == performType) {
            /**
             * 发起任务并直接完成
             */
            flowTaskTbs.addAll(saveHisTask(flowTaskTb, TaskState.complete, execution.getFlowActor(), execution));


        } else if (PerformType.sort == performType) {
            /**
             * 按顺序依次审批，一个任务按顺序多个参与者依次添加
             */
            FlowTaskTb cloneTask = flowTaskTb.cloneTask();
            cloneTask.setSort(cloneTask.getSort() + 1);
            flowTaskTbMapper.insert(cloneTask);
            flowTaskTbs.add(cloneTask);
            FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(execution.getNextFlowActor() == null ? flowActorList.get(0) : execution.getNextFlowActor(), cloneTask.getId(), cloneTask.getInstanceId(), cloneTask.getTaskNodeId());
            flowTaskActorTbMapper.insert(flowTaskActorTb);
            /**
             * 任务事件通知
             */
            taskNotify(EventType.create, () -> flowTaskTb);


        } else if (PerformType.countersign == performType) {
            /**
             * 每个参与者生成一条任务 ,无顺序要有
             */
            flowActorList.forEach(flowActor -> {
                FlowTaskTb cloneTask = flowTaskTb.cloneTask();
                flowTaskTbMapper.insert(cloneTask);
                FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(cloneTask, flowActor);
                flowTaskActorTbMapper.insert(flowTaskActorTb);
                flowTaskTbs.add(cloneTask);
            });
            /**
             * 任务事件通知
             */
            taskNotify(EventType.create, () -> flowTaskTb);

        } else if (PerformType.orSign == performType) {
            /**
             * 生成一个任务，多个参与者
             */
            flowTaskTbMapper.insert(flowTaskTb);
            flowActorList.forEach(flowActor -> {
                FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(flowActor, flowTaskTb.getId(), flowTaskTb.getInstanceId(), flowTaskTb.getTaskNodeId());
                flowTaskActorTbMapper.insert(flowTaskActorTb);
            });
            flowTaskTbs.add(flowTaskTb);
            /**
             * 任务事件通知
             */
            taskNotify(EventType.create, () -> flowTaskTb);


        } else if (PerformType.copy == performType) {
            FlowHisTaskTb flowHisTaskTb = FlowHisTaskTb.of(flowTaskTb, TaskState.complete);
            flowHisTaskTbMapper.insert(flowHisTaskTb);
            flowActorList.forEach(flowActor -> {
                FlowHisTaskActorTb flowTaskActorTb = FlowHisTaskActorTb.ofFlowHisTask(flowActor, flowHisTaskTb.getId(), flowHisTaskTb.getInstanceId(), flowHisTaskTb.getTaskNodeId());
                flowHisTaskActorTbMapper.insert(flowTaskActorTb);

                //记录提交记录
                FlowHisCommitTb flowHisCommitTb = FlowHisCommitTb.of(flowActor, flowHisTaskTb, null, TaskState.complete);
                flowHisCommitTbMapper.insert(flowHisCommitTb);
            });
            execution.setFlowTaskTb(flowHisTaskTb);

            flowTaskTbs.add(flowHisTaskTb);
            /**
             * 任务事件通知
             */
            taskNotify(EventType.complete, () -> flowTaskTb);
        } else if (PerformType.unknown == performType) {
            // 未知参与类型
            flowTaskTb.setVariable(EasyFlowContext.toJson(execution.getArgs()));
            flowTaskTbMapper.insert(flowTaskTb);
            if (ObjectUtils.isNotEmpty(flowActorList)) {
                // 发起人保存参与者
                flowActorList.forEach(flowActor -> {
                    FlowTaskActorTb flowTaskActorTb = FlowTaskActorTb.ofFlowTask(flowActor, flowTaskTb.getId(), flowTaskTb.getInstanceId(), flowTaskTb.getTaskNodeId());
                    flowTaskActorTbMapper.insert(flowTaskActorTb);
                });
            }
            flowTaskTbs.add(flowTaskTb);
            /**
             * 创建任务事件通知
             */
            taskNotify(EventType.create, () -> flowTaskTb);
        }
        return flowTaskTbs;
    }


    protected void taskNotify(EventType eventType, Supplier<FlowTaskTb> supplier) {
        if (null != taskListener) {
            taskListener.notify(eventType, supplier);
        }
    }

}
