package com.easyflow.engine.enums;

/**
 * 节点类型
 */
public enum NodeType {

    /**
     * 发起节点
     */
    start(0),
    /**
     * 审批节点
     */
    approve(1),
    /**
     * 抄送节点
     */
    copy(2),
    /**
     * 条件节点
     */
    condition(3),
    /**
     * 条件审批
     */
    conditionApprove(4),

    deal(5),

    /**
     * 结束节点
     */
    over(99)
    ;
    private Integer value;

    NodeType(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }

}


