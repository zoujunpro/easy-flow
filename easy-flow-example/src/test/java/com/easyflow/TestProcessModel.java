package com.easyflow;

import cn.hutool.json.JSONUtil;
import com.easyflow.engine.model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestProcessModel {
    public static void main(String[] args) {
        ProcessModel processModel = new ProcessModel();
        processModel.setProcessName("测试流程");
        processModel.setProcessKey("process");
        processModel.setInstanceUrl("");
        processModel.setNodeConfig(getRootNodeModel());
        System.out.println(JSONUtil.toJsonStr(processModel));
    }

    public static NodeModel getRootNodeModel() {
        NodeModel nodeModel = new NodeModel();
        nodeModel.setNodeId(System.currentTimeMillis()+"");
        nodeModel.setNodeName("发起人");
        nodeModel.setNodeType(0);
        nodeModel.setUseScope(0);
        nodeModel.setNodeActorList(null);
        nodeModel.setApprovalType(null);
        nodeModel.setSetApprove(null);
        nodeModel.setExamineLevel(null);
        nodeModel.setDirectorLevel(null);
        nodeModel.setTerm(null);
        nodeModel.setTermMode(null);
        nodeModel.setExamineMode(null);
        nodeModel.setConditionNodes(null);
        nodeModel.setNoticeType(null);
        nodeModel.setExtendConfig(null);
        nodeModel.setChildNode(getConditionChildNode());
        nodeModel.setParentNode(null);
        return nodeModel;
    }

    public static NodeModel getApproveNodeModel(String nodeName,String userName,String userId) {
        NodeModel nodeModel = new NodeModel();
        nodeModel.setNodeId(System.currentTimeMillis()+"");
        nodeModel.setNodeName(nodeName);
        nodeModel.setNodeType(1);
        nodeModel.setUseScope(1);
        nodeModel.setNodeActorList(Arrays.asList(new NodeActor(userId,userName)));
        nodeModel.setApprovalType(2);
        nodeModel.setSetApprove(5);
        nodeModel.setExamineLevel(null);
        nodeModel.setDirectorLevel(null);
        nodeModel.setTerm(null);
        nodeModel.setTermMode(1);
        nodeModel.setExamineMode(2);
        nodeModel.setConditionNodes(null);
        nodeModel.setNoticeType(null);
        nodeModel.setExtendConfig(null);
        return nodeModel;
    }

    public static NodeModel getCopyNodeModel(String nodeName,String userName,String userId) {
        NodeModel nodeModel = new NodeModel();
        nodeModel.setNodeId(System.currentTimeMillis()+"");
        nodeModel.setNodeName(nodeName);
        nodeModel.setNodeType(2);
        nodeModel.setUseScope(1);
        nodeModel.setNodeActorList(Arrays.asList(new NodeActor(userId,userName)));
        nodeModel.setApprovalType(2);
        nodeModel.setSetApprove(5);
        nodeModel.setExamineLevel(null);
        nodeModel.setDirectorLevel(null);
        nodeModel.setTerm(null);
        nodeModel.setTermMode(1);
        nodeModel.setExamineMode(2);
        nodeModel.setConditionNodes(null);
        nodeModel.setNoticeType(null);
        nodeModel.setExtendConfig(null);
        return nodeModel;
    }

    public static NodeModel getConditionChildNode() {
        NodeModel nodeModel = new NodeModel();
        nodeModel.setNodeId(System.currentTimeMillis()+"");
        nodeModel.setNodeName("路由节点");
        nodeModel.setNodeType(4);
        List<ConditionNode> list = new ArrayList<>();
        nodeModel.setConditionNodes(list);
        ConditionNode conditionNode1 = new ConditionNode();
        conditionNode1.setNodeId(System.currentTimeMillis()+"");
        conditionNode1.setNodeName("长期");
        conditionNode1.setType(3);
        conditionNode1.setPriorityLevel(1);
        conditionNode1.setConditionList(getNodeExpression1());
        conditionNode1.setChildNode(getApproveNodeModel("总经理审批","张三","1"));
        list.add(conditionNode1);
        ConditionNode conditionNode2 = new ConditionNode();
        conditionNode2.setNodeId(System.currentTimeMillis()+"");
        conditionNode2.setNodeName("长期");
        conditionNode2.setType(3);
        conditionNode2.setPriorityLevel(1);
        conditionNode2.setConditionList(getNodeExpression2());
        conditionNode2.setChildNode(getApproveNodeModel("部门负责人","李四","2"));
        list.add(conditionNode2);
        nodeModel.setChildNode(getCopyNodeModel("抄送人","邹军","3"));
        return nodeModel;
    }


    public static List<List<NodeExpression>>  getNodeExpression1(){
        List<List<NodeExpression>> result=new ArrayList<>();
        List<NodeExpression> list=new ArrayList<>();
        NodeExpression nodeExpression1 = new NodeExpression();
        nodeExpression1.setLabel("日期");
        nodeExpression1.setField("day");
        nodeExpression1.setOperator(">");
        nodeExpression1.setValue("7");
        list.add(nodeExpression1);
        result.add(list);
        return result;
    }
    public static List<List<NodeExpression>>  getNodeExpression2(){
        List<List<NodeExpression>> result=new ArrayList<>();
        List<NodeExpression> list=new ArrayList<>();
        NodeExpression nodeExpression2 = new NodeExpression();
        nodeExpression2.setLabel("日期");
        nodeExpression2.setField("day");
        nodeExpression2.setOperator("<=");
        nodeExpression2.setValue("7");
        list.add(nodeExpression2);
        result.add(list);
        return result;
    }

    public static void demo(){
        ProcessModel processModel=new ProcessModel();
        processModel.setProcessName("流程名称");
        processModel.setProcessKey("流程ID");

        NodeModel nodeModel=new NodeModel();
        nodeModel.setNodeId("1001");
        nodeModel.setNodeName("节点名称");
        nodeModel.setNodeType(1);
        nodeModel.setUseScope(1);
        nodeModel.setNodeActorList(Arrays.asList(new NodeActor("1","用户/角色")));
        nodeModel.setApprovalType(3);
        nodeModel.setSetApprove(1);
        nodeModel.setExamineLevel(1);
        nodeModel.setDirectorLevel(1);
        nodeModel.setTerm(1);
        nodeModel.setTermMode(1);
        nodeModel.setExamineMode(1);
        nodeModel.setChildNode(getConditionChildNode());
        nodeModel.setNoticeType(1);
        nodeModel.setExtendConfig(null);
        processModel.setNodeConfig(nodeModel);
        System.out.println(JSONUtil.toJsonStr(processModel));

    }
}
