package com.easyflow.engine.dto;

import com.easyflow.engine.model.NodeModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class NodePreviewDTO {

    private String nodeId;

    private String nodeName;

    private Integer nodeType;

    private Integer examineMode;

    private List<NodeUser> nodeUserList = new ArrayList<>();

    @Data
    private class NodeUser {

        private String userId;

        private String userName;

        private Date time;

        private Integer status;

        private Integer type;

        private String remarks;


    }

    public NodePreviewDTO addNodeUser(String userId, String userName, Date time,String remarks,Integer status,Integer type){
        NodeUser nodeUser=new NodeUser();
        nodeUser.setUserId(userId);
        nodeUser.setUserName(userName);
        nodeUser.setTime(time);
        nodeUser.setStatus(status);
        nodeUser.setType(type);
        nodeUser.setRemarks(remarks);
        this.nodeUserList.add(nodeUser);
        return this;
    }

    public static NodePreviewDTO of(NodeModel nodeModel) {
        NodePreviewDTO nodePreviewDTO = new NodePreviewDTO();
        nodePreviewDTO.setNodeId(nodeModel.getNodeId());
        nodePreviewDTO.setNodeName(nodeModel.getNodeName());
        nodePreviewDTO.setNodeType(nodeModel.getNodeType());
        nodePreviewDTO.setExamineMode(nodeModel.getExamineMode());
        return nodePreviewDTO;
    }

}
