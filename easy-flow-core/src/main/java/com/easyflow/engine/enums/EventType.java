package com.easyflow.engine.enums;

/**
 * 流程引擎监听类型
 *
 */
public enum EventType {
    /**
     * 创建
     */
    create,
    /**
     * 完成
     */
    complete,
    /**
     * 撤销
     */
    revoke,
    /**
     * 终止
     */
    terminate,
    /**
     * 更新
     */
    update,
    /**
     * 删除
     */
    delete,
    /**
     * 驳回
     */
    reject,
    /**
     * 超时
     */
    timeout,
}
