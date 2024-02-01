package com.easyflow.engine.enums;

public enum ApprovalType {
    /**
     * 自动通过
     */
    auto(1),
    /**
     * 手动执行
     */
    handle(2),
    /**
     * 自动拒绝
     */
    refuse(3),
    ;
    private Integer value;

    public Integer getValue() {
        return value;
    }

    ApprovalType(Integer value) {
        this.value = value;
    }


}
