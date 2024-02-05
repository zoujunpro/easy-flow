package com.easyflow.engine.dto;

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

    private List<NoticeUser> noticeUserList;

    @Data
    private class NodeUser {

        private String userName;

        private Date time;

        private Integer status;

        private Integer type;

        private String remarks;
    }

    @Data
    public class NoticeUser{
        private String userName;
        private String portalUrl;
        private String flag;
    }

    public NodePreviewDTO addNodeUser( String userName, Date time,String remarks,Integer status,Integer type){
        NodeUser nodeUser=new NodeUser();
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
        nodePreviewDTO.setNodeName(nodeModel.getNodeName());
        nodePreviewDTO.setNodeType(nodeModel.getNodeType());
        nodePreviewDTO.setExamineMode(nodeModel.getExamineMode());
        nodePreviewDTO.setApprovalType(nodeModel.getApprovalType());
        return nodePreviewDTO;
    }

}
