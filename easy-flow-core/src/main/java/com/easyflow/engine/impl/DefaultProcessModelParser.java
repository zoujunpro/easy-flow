package com.easyflow.engine.impl;

import cn.hutool.json.JSONUtil;
import com.easyflow.engine.ProcessModelParser;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.model.ProcessModel;

public class DefaultProcessModelParser implements ProcessModelParser {

    @Override
    public ProcessModel parse(String content) {
        ProcessModel processModel = EasyFlowContext.fromJson(content, ProcessModel.class);
        processModel.buildParentNode(processModel.getNodeConfig());
        return processModel;
    }

    @Override
    public ProcessModel parseNoBuildParent(String content) {
        ProcessModel processModel = EasyFlowContext.fromJson(content, ProcessModel.class);
        return processModel;
    }
}
