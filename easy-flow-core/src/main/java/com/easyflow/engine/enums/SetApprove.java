package com.easyflow.engine.enums;

public enum SetApprove {
    owner(1),
    optional(2),
    role(3),
    members(4),
    superior(5),
    continuous_superior(6),
    manager(7),
    ;
    private Integer value;

    SetApprove(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
