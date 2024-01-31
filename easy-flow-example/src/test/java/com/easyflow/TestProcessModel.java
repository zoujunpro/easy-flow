package com.easyflow;

import cn.hutool.json.JSONUtil;
import com.easyflow.engine.model.NodeActor;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;

import java.util.List;

public class TestProcessModel {
    public static void main(String[] args) {
        ProcessModel processModel=new ProcessModel();
        processModel.setProcessName("测试流程");
        processModel.setProcessKey("process");
        processModel.setInstanceUrl("");
        processModel.setNodeConfig(getNodeModel());
        System.out.println(JSONUtil.toJsonStr(processModel));
    }
    public static NodeModel getNodeModel(){
        NodeModel nodeModel=new NodeModel();
        nodeModel.setNodeId(1000001L);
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
        nodeModel.setChildNode(null);
        nodeModel.setParentNode(null);
        return nodeModel;
    }
}
