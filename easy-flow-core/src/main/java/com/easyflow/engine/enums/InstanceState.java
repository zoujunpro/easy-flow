package com.easyflow.engine.enums;

/**
 * 流程实例状态
 */
public enum InstanceState {
    /**
     * 审批中
     */
    active(1),
    /**
     * 审批通过
     */
    completed(2),
    /**
     * 审批拒绝
     */
    reject(3),
    /**
     * 撤销审批
     */
    revoke(4),
    /**
     * 超时结束
     */
    timeout(5),

    ;
    private Integer value;

    InstanceState(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
