/*
 * Copyright 2023-2025 Licensed under the AGPL License
 */
package com.easyflow.engine.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 流程状态
 *
 * @author zoujun
 * @since 1.0
 */
@Getter
public enum

TaskState {
    /**
     * 活动
     */
    active(0),
    /**
     * 跳转
     */
    jump(1),
    /**
     * 完成
     */
    complete(2),
    /**
     * 拒绝
     */
    reject(3),
    /**
     * 撤销审批
     */
    revoke(4),
    /**
     * 超时
     */
    timeout(5),
    /**
     * 终止
     */
    terminate(6);

    private final int value;

    TaskState(int value) {
        this.value = value;
    }

}
