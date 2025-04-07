/*
 * Copyright 2023-2025 Licensed under the AGPL License
 */
package com.easyflow.engine.impl;


import com.easyflow.engine.Expression;
import com.easyflow.engine.model.NodeExpression;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

/**
 * Spring el表达式解析器
 *
 * <p>
 * 尊重知识产权，不允许非法使用，后果自负
 * </p>
 *
 * @author ximu
 * @since 1.0
 */
public class SpelExpression implements Expression {
    private final ExpressionParser parser;

    public SpelExpression() {
        parser = new SpelExpressionParser();
    }

    @Override
    public boolean eval(List<List<NodeExpression>> conditionList, Map<String, Object> args) {
        return this.eval(conditionList, expr -> {
            EvaluationContext context = new StandardEvaluationContext();
            for (Entry<String, Object> entry : args.entrySet()) {
                context.setVariable(entry.getKey(), Objects.nonNull(entry.getValue())?(isNumber(entry.getValue().toString())?Double.valueOf(entry.getValue().toString()):entry.getValue().toString()):null);
            }
            return parser.parseExpression(expr).getValue(context, Boolean.class);
        });
    }

    public static void main(String[] args) {
        ExpressionParser pa=new SpelExpressionParser();
        EvaluationContext context = new StandardEvaluationContext();
        context.setVariable("purchaseTotalAmount",1000);
        context.setVariable("purchaseTypeCode",1);
        Boolean ss= pa.parseExpression("#purchaseTotalAmount<5000 && #purchaseTypeCode==1").getValue(context,Boolean.class);

       // boolean s=pa.parseExpression("#species == a").getValue(context,Boolean.class);
        System.out.println(ss);

    }
}
