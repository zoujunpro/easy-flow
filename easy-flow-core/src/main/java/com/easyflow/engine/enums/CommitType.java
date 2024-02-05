package com.easyflow.engine.enums;

public enum CommitType {
    TYPE_1(1, "已提交"),
    TYPE_2(2, "已同意"),
    TYPE_3(3, "已拒绝"),
    TYPE_4(4, "已处理"),
    TYPE_5(5, "已撤销"),
    TYPE_6(6, "自动抄送"),
    TYPE_7(7, "已超时"),
    TYPE_8(8, "已结束"),
    ;
    private Integer type;
    private String desc;


    CommitType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static CommitType getCommitType(Integer taskState, Integer nodeType) {
        if (nodeType == NodeType.start.getValue()) {
            return CommitType.TYPE_1;
        } else if (nodeType == NodeType.copy.getValue()) {
            return CommitType.TYPE_6;
        } else if (nodeType == NodeType.over.getValue()) {
            return CommitType.TYPE_8;
        }
        if (TaskState.timeout.getValue() == taskState) {
            return CommitType.TYPE_7;
        } else if (TaskState.revoke.getValue() == taskState) {
            return CommitType.TYPE_5;
        } else if (TaskState.reject.getValue() == taskState) {
            return CommitType.TYPE_3;
        } else if (TaskState.complete.getValue() == taskState) {
            if (NodeType.approve.getValue() == nodeType) {
                return CommitType.TYPE_2;
            } else if (NodeType.deal.getValue() == nodeType) {
                return CommitType.TYPE_4;
            }
        }
        return null;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
