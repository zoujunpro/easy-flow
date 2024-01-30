/*
 * Copyright 2023-2025 Licensed under the AGPL License
 */
package com.easyflow.engine.model;

import lombok.Getter;
import lombok.Setter;

/**
 * JSON BPM 节点表达式条件
 *
 *
 * @author zoujun
 * @since 1.0
 */
@Getter
@Setter
public class NodeExpression {
    /**
     * 名称
     */
    private String label;
    /**
     * 属性
     */
    private String field;
    /**
     * 操作
     */
    private String operator;
    /**
     * 内容
     */
    private String value;

}
