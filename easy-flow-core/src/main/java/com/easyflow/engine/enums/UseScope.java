package com.easyflow.engine.enums;

/**
 * 使用范围
 */
public enum UseScope {
    /**
     * 全部人员
     */
    all(0),
    /**
     * 指定人员
     */
    people(1),
    /**
     * 指定角色
     */
    role(2),
    /**
     * 指定部门
     */
    dept(3),

    /**
     * 均不可提交
     */
    no(4),

    ;
    private Integer value;

    UseScope(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
