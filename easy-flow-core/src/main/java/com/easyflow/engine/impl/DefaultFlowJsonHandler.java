package com.easyflow.engine.impl;


import cn.hutool.json.JSONUtil;
import com.easyflow.engine.handler.FlowJsonHandler;

public class DefaultFlowJsonHandler implements FlowJsonHandler {
    @Override
    public String toJson(Object object) {
        return JSONUtil.toJsonStr(object);
    }

    @Override
    public <T> T fromJson(String jsonString, Class<T> clazz) {
        return JSONUtil.toBean(jsonString,clazz);
    }
}
