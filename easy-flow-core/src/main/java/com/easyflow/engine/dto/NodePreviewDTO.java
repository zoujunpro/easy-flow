package com.easyflow.engine.dto;

import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.model.NodeModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class NodePreviewDTO {

    private String nodeName;

    private Integer nodeType;

    private Integer examineMode;

    private Integer approvalType;

    private List<NodeUser> nodeUserList = new ArrayList<>();


    @Data
    private class NodeUser {

        private String userId;

        private String username;

        private Date time;

        private String desc;

        private Integer type;

        private String remarks;

    }


    public NodePreviewDTO addNodeUser(String userId ,String username, Date time, String remarks, String desc, Integer type){
        NodeUser nodeUser=new NodeUser();
        nodeUser.setUsername(username);
        nodeUser.setUserId(userId);
        nodeUser.setTime(time);
        nodeUser.setDesc(desc);
        nodeUser.setType(type);
        nodeUser.setRemarks(remarks);
        this.nodeUserList.add(nodeUser);
        return this;
    }

    public static NodePreviewDTO of(NodeModel nodeModel) {
        NodePreviewDTO nodePreviewDTO = new NodePreviewDTO();
        nodePreviewDTO.setNodeName(nodeModel.getNodeName());
        nodePreviewDTO.setNodeType(nodeModel.getNodeType());
        nodePreviewDTO.setExamineMode(nodeModel.getExamineMode());
        nodePreviewDTO.setApprovalType(nodeModel.getApprovalType());
        return nodePreviewDTO;
    }

}
