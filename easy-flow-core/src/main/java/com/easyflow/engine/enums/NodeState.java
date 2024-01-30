package com.easyflow.engine.enums;

/**
 *节点状态
 */
public enum NodeState {
    /**进行中*/
    active(1),
    /**完成*/
    completed(2),
    /**驳回*/
    reject(3),
    ;
    private Integer value;

    NodeState(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
