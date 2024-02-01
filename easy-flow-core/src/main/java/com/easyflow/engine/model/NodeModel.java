package com.easyflow.engine.model;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.Expression;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.ApprovalType;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.PerformType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.Assert;

import java.util.*;

@Getter
@Setter
public class NodeModel {
    /**
     * 节点Id
     */
    private String nodeId;
    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 节点类型 {@link com.easyflow.engine.enums.NodeType}
     * <p>
     * 0，发起人
     * 1，审批人
     * 2，抄送人
     * 3，条件审批
     * 4，条件分支
     * 5，办理流程
     * </p>
     */
    private Integer nodeType;
    /**
     * 使用范围 {@link com.easyflow.engine.enums.UseScope}
     * <p>
     * 0，全部人员
     * 1，指定人员
     * 2，指定角色
     * 3，指定部门
     * 4，均不可提交
     * </p>
     */
    private Integer useScope;

    /**
     * 参与成员
     */
    private List<NodeActor> nodeActorList;


    /**
     * 审批类型{@link com.easyflow.engine.enums.ApprovalType}
     * 自动通过 1
     * 手动执行 2
     * 自动拒绝 3
     */
    private Integer approvalType;

    /**
     * 设置审批人
     *
     * 1发起人自己
     * 2发起热自选
     * 3角色
     * 4指定成员
     * 5上级
     * 6连续上级
     * 7部门负责人
     */
    private Integer setApprove;

    /**
     * 指定主管层级
     */
    private Integer examineLevel;
    /**
     * 自定义连续主管审批层级
     */
    private Integer directorLevel;

    /**
     * 审批期限
     */
    private Integer term;
    /**
     * 审批期限超时后执行类型
     * <p>
     * 1 自动通过
     * 2 自动拒绝
     */
    private Integer termMode;

    /**
     * 多人审批时审批方式 {@link PerformType}
     * <p>
     * 1，按顺序依次审批
     * 2，会签 (可同时审批，每个人必须审批通过)
     * 3，或签 (有一人审批通过即可)
     * </p>
     */
    private Integer examineMode;

    /**
     * 条件节点列表
     */
    private List<ConditionNode> conditionNodes;

    /**
     * 抄送节点的通知方式
     * 1邮件通知
     * 2站内通知
     * 3短信通知
     */
    private Integer noticeType;

    /**
     * 扩展配置，用于存储表单权限、操作权限 等控制参数配置
     */
    private Map<String, Object> extendConfig;
    /**
     * 子节点
     */
    private NodeModel childNode;
    /**
     * 父节点，模型 json 不存在该属性、属于逻辑节点
     */
    private NodeModel parentNode;


    /**
     * 获取process定义的指定节点名称的节点模型
     *
     * @param nodeId 节点ID
     * @return {@link NodeModel}
     */
    public NodeModel getNode(String nodeId) {
        if (Objects.equals(this.nodeId, nodeId)) {
            return this;
        }
        if (null != conditionNodes) {
            NodeModel fromConditionNode = getFromConditionNodes(nodeId);
            if (fromConditionNode != null) {
                return fromConditionNode;
            }
        }
        // 条件节点中没有找到 那么去它的同级子节点中继续查找
        if (null != childNode) {
            return childNode.getNode(nodeId);
        }
        return null;
    }

    /**
     * 从条件节点中获取节点
     *
     * @param nodeId 节点Id
     * @return {@link NodeModel}
     */
    private NodeModel getFromConditionNodes(String nodeId) {
        for (ConditionNode conditionNode : conditionNodes) {
            NodeModel conditionChildNode = conditionNode.getChildNode();
            if (null != conditionChildNode) {
                NodeModel nodeModel = conditionChildNode.getNode(nodeId);
                if (null != nodeModel) {
                    return nodeModel;
                }
            }
        }
        return null;
    }

    /**
     * 下一个执行节点
     */
    public Optional<NodeModel> nextNode() {
        NodeModel nextNode = this.getChildNode();
        if (null == nextNode) {
            // 如果当前节点完成，并且该节点为条件节点，找到主干执行节点继续执行
            nextNode = findNextNode(this);
        }
        return Optional.ofNullable(nextNode);
    }

    /**
     * 递归查找下一个执行节点
     *
     * @param nodeModel 当前节点
     * @return 流程节点模型
     */
    private static NodeModel findNextNode(NodeModel nodeModel) {
        NodeModel parentNode = nodeModel.getParentNode();
        if (null == parentNode || Objects.equals(NodeType.start.getValue(), parentNode.getNodeType())) {
            // 递归至发起节点，流程结束
            return null;
        }

        // 如果当前节点不是条件分支的子节点、而是条件审批的子节点
        if (parentNode.isConditionNode()) {
            NodeModel childNode = parentNode.getChildNode();
            if (null != childNode && !Objects.equals(childNode.getNodeName(), nodeModel.getNodeName())) {
                // 条件执行节点，返回子节点
                return childNode;
            }
        }

        // 往上继续找下一个执行节点
        return findNextNode(parentNode);
    }

    /**
     * 判断是否为条件节点
     */
    public boolean isConditionNode() {
        return NodeType.condition.getValue() == nodeType || NodeType.conditionApprove.getValue() == nodeType;
    }

    public boolean execute(Execution execution) {
        EasyFlowContext easyFlowContext = execution.getEasyFlowContext();
        FlowTaskTb flowTaskTb = execution.getFlowTaskTb();
        FlowActor flowActor = execution.getFlowActor();
        FlowInstanceTb flowInstanceTb = execution.getFlowInstanceTb();
        Map<String, Object> args = execution.getArgs();
        Assert.notNull(easyFlowContext, "EasyFlowContext parameter cannot be empty");
        Assert.notNull(flowTaskTb, "FlowTaskTb parameter cannot be empty");
        Assert.notNull(flowActor, "FlowActor parameter cannot be empty");
        Assert.notNull(flowInstanceTb, "FlowInstanceTb parameter cannot be empty");
        Optional<NodeModel> nextNodeModelOptional = this.nextNode();
        if (nextNodeModelOptional.isPresent()) {
            // 执行流程节点
            if (CollectionUtil.isNotEmpty(this.getConditionNodes())) {
                Assert.notEmpty(args, "Execution parameter cannot be empty");
                Expression expression = easyFlowContext.getExpression();
                Optional<ConditionNode> conditionNodeOptional = this.getConditionNodes().stream().sorted(Comparator.comparing(ConditionNode::getPriorityLevel))
                        .filter(t -> expression.eval(t.getConditionList(), args)).findFirst();
                Assert.isTrue(conditionNodeOptional.isPresent(), "Not found executable ConditionNode");
                /*
                 * 执行创建条件任务
                 */
                if (conditionNodeOptional.isPresent()) {
                    NodeModel childNode = conditionNodeOptional.get().getChildNode();
                    if (null == childNode) {
                        // 当前条件节点无执行节点，进入当前执行条件节点的下一个节点
                        childNode = this.getChildNode();
                    }
                    if (null != childNode) {
                        childNode.execute(execution);
                    } else {
                        // 不存在任何子节点结束流程
                        return execution.endInstance(InstanceState.completed);
                    }
                }
            }
            /*
             * 执行 2、审批任务 3、创建抄送 5、办理任务
             */
            if (Objects.equals(this.getNodeType(), NodeType.approve.getValue())
                    || Objects.equals(this.getNodeType(), NodeType.copy.getValue())
                    || Objects.equals(this.getNodeType(), NodeType.deal.getValue())) {
                return easyFlowContext.createTask(this, new Execution(flowTaskTb, args, flowActor, flowInstanceTb, easyFlowContext));
            }

            /*
             * 不存在子节点，不存在其它分支节点，当前执行节点为最后节点 并且当前节点不是审批节点
             * 执行结束流程处理器
             */
            if (null == this.getChildNode() && null == this.getConditionNodes()) {
                if (!this.nextNode().isPresent() && this.getNodeType() != 1) {
                    return execution.endInstance(InstanceState.completed);
                }
            }
            return true;
        }
        return execution.endInstance(InstanceState.completed);
    }
}
