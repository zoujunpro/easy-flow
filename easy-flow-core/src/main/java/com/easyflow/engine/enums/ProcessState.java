package com.easyflow.engine.enums;

/**
 * 流程模板状态
 */
public enum ProcessState {
    /**
     * 启用
     */
    active(1),
    /**
     * 未启用
     */
    inactive(0),
    ;
    private Integer value;

    ProcessState(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
