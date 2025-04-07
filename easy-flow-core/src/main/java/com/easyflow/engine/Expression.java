/*
 * Copyright 2023-2025 Licensed under the AGPL License
 */
package com.easyflow.engine;


import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.engine.model.NodeExpression;
import com.easyflow.engine.util.NumberUtil;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * EL 表达式
 *
 * @author hubin
 * @since 1.0
 */
public interface Expression {

    /**
     * 根据表达式串、参数解析表达式并返回指定类型
     *
     * @param conditionList 条件组列表
     * @param args          参数列表
     * @return T 返回对象
     */
    boolean eval(List<List<NodeExpression>> conditionList, Map<String, Object> args);

    /**
     * 根据表达式串、参数解析表达式并返回指定类型
     *
     * @param conditionList 条件组列表
     * @param evalFunc      执行表单式函数
     * @return true 成功 false 失败
     */
    default boolean eval(List<List<NodeExpression>> conditionList, Function<String, Boolean> evalFunc) {
        if (CollectionUtil.isEmpty(conditionList)) {
            return true;
        }
        String expr = conditionList.stream().map(cl -> cl.stream().map(t -> "#" + t.getField() + t.getOperator() +(isNumber(t.getValue())?t.getValue(): "'"+t.getValue()+"'"))
                .collect(Collectors.joining(" && "))).collect(Collectors.joining(" || "));
        return evalFunc.apply(expr);
    }

    default boolean isNumber(String s){
        return s.matches("-?\\d+(\\.\\d+)?"); // 匹配整数或小数，包括负数
    }


}
