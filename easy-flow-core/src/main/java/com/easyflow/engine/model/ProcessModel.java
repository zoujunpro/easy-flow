package com.easyflow.engine.model;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.Expression;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.enums.NodeType;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.Assert;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
public class ProcessModel {
    /**
     * 流程名称
     */
    private String processName;
    /**
     * 流程 key
     */
    private String processKey;

    /**
     * 实例地址
     */
    private String instanceUrl;

    private String remark;

    /**
     * 节点信息
     */
    private NodeModel nodeConfig;


    public ProcessModel buildSelfFlowActor(Map<String, SelfFlowActor> stringSelfFlowActorMap,NodeModel rootNode) {
        if (stringSelfFlowActorMap.containsKey(rootNode.getNodeId())) {
            if (stringSelfFlowActorMap.containsKey(rootNode.getNodeId())) {
                SelfFlowActor selfFlowActor = stringSelfFlowActorMap.get(rootNode.getNodeId());
                List<NodeActor> nodeActorList = selfFlowActor.getNodeActorList().stream().map(selfActor -> new NodeActor(selfActor.getId(), selfActor.getName())).collect(Collectors.toList());
                rootNode.setNodeActorList(nodeActorList);
            }
        }
        List<ConditionNode> conditionNodes = rootNode.getConditionNodes();
        for (ConditionNode conditionNode : conditionNodes) {
            NodeModel conditionChildNode = conditionNode.getChildNode();
            if (null != conditionChildNode) {
                buildSelfFlowActor(stringSelfFlowActorMap, conditionChildNode);
            }
        }
        NodeModel childNode = rootNode.getChildNode();
        if (null != childNode) {
            buildSelfFlowActor(stringSelfFlowActorMap, childNode);
        }
        return this;
    }


    /**
     * 构建父节点
     *
     * @param rootNode 根节点
     */
    public void buildParentNode(NodeModel rootNode) {
        List<ConditionNode> conditionNodes = rootNode.getConditionNodes();
        if (null != conditionNodes) {
            for (ConditionNode conditionNode : conditionNodes) {
                NodeModel conditionChildNode = conditionNode.getChildNode();
                if (null != conditionChildNode) {
                    conditionChildNode.setParentNode(rootNode);
                    this.buildParentNode(conditionChildNode);
                }
            }
        }
        NodeModel childNode = rootNode.getChildNode();
        if (null != childNode) {
            childNode.setParentNode(rootNode);
            this.buildParentNode(childNode);
        }
    }

    /**
     * 获取process定义的指定节点名称的节点模型
     *
     * @param nodeId 节点Id
     * @return {@link NodeModel}
     */
    public NodeModel getNode(String nodeId) {
        return null == nodeConfig ? null : nodeConfig.getNode(nodeId);
    }

    public boolean executeModel(String nodeId, Execution execution) {
        NodeModel currentNodeModel = this.getNode(nodeId);
        Optional<NodeModel> executeNodeOptional = currentNodeModel.nextNode();
        if (executeNodeOptional.isPresent()) {
            // 执行流程节点
            NodeModel executeNode = executeNodeOptional.get();
            return executeNode.execute(execution);
        }
        /*
         * 无执行节点流程结束
         */
        return execution.endInstance(InstanceState.completed);

    }


    public List<NodeModel> findPreExecutionModel(Map<String, Object> args, EasyFlowContext easyFlowContext) {
        List<NodeModel> list = new ArrayList<>();
        list.add(this.nodeConfig);
        findPreExecutionModel(this.nodeConfig, args, easyFlowContext, list);
        return list;
    }

    private void findPreExecutionModel(NodeModel rootNode, Map<String, Object> args, EasyFlowContext easyFlowContext, List<NodeModel> list) {
        List<ConditionNode> conditionNodes = rootNode.getConditionNodes();
        if (CollectionUtil.isNotEmpty(conditionNodes)) {
            Assert.notEmpty(args, "Execution parameter cannot be empty");
            Expression expression = easyFlowContext.getExpression();
            Optional<ConditionNode> conditionNodeOptional = conditionNodes.stream().sorted(Comparator.comparing(ConditionNode::getPriorityLevel))
                    .filter(t -> expression.eval(t.getConditionList(), args)).findFirst();
            if (conditionNodeOptional.isPresent()) {
                NodeModel childNode = conditionNodeOptional.get().getChildNode();
                if (NodeType.conditionApprove.getValue() != childNode.getNodeType() && NodeType.condition.getValue() != childNode.getNodeType()) {
                    list.add(childNode);
                }
                findPreExecutionModel(childNode, args, easyFlowContext, list);
            }
        }

        NodeModel childNode = rootNode.getChildNode();
        if (null != childNode) {
            if (NodeType.conditionApprove.getValue() != childNode.getNodeType() && NodeType.condition.getValue() != childNode.getNodeType()) {
                list.add(childNode);
            }
            findPreExecutionModel(childNode, args, easyFlowContext, list);
        }
    }


}
