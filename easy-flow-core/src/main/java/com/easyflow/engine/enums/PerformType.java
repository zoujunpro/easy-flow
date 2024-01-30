package com.easyflow.engine.enums;

import java.util.Arrays;

public enum PerformType {
    /**
     * 未知
     */
    unknown(-1),
    /**
     * 发起
     */
    start(0),
    /**
     * 按顺序依次审批
     */
    sort(1),
    /**
     * 会签 (可同时审批，每个人必须审批通过)
     */
    countersign(2),
    /**
     * 或签 (有一人审批通过即可)
     */
    orSign(3),
    /**
     * 办理
     */
    deal(4),
    /**
     * 抄送
     */
    copy(9);
    ;
    private Integer value;

    public Integer getValue() {
        return value;
    }

    PerformType(Integer value) {
        this.value = value;
    }

    public static PerformType get(Integer value) {
        if (null == value) {
            return unknown;
        }
        return Arrays.stream(PerformType.values()).filter(s -> s.getValue() == value).findFirst().orElse(unknown);
    }
}
