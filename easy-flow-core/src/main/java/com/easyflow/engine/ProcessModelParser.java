package com.easyflow.engine;

import com.easyflow.engine.model.ProcessModel;

public interface ProcessModelParser {

    /**
     * 流程模型 JSON 解析
     *
     * @param content  模型内容 JSON 格式
     * @return 流程模型
     */
    ProcessModel parse(String content);

    ProcessModel parseNoBuildParent(String content);
}
