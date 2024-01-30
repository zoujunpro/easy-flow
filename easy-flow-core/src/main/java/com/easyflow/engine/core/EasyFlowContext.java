package com.easyflow.engine.core;

import cn.hutool.core.util.ObjectUtil;
import com.easyflow.engine.*;
import com.easyflow.engine.handler.FlowJsonHandler;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.impl.DefaultFlowJsonHandler;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.engine.impl.DefaultProcessModelParser;
import com.easyflow.engine.util.Assert;
import lombok.Data;
import lombok.Setter;


public class EasyFlowContext {

    /**
     * 默认processModel解析器
     */
    private static final DefaultFlowJsonHandler defaultFlowJsonHandler = new DefaultFlowJsonHandler();
    /**
     * 静态注入流程模型解析器
     */
    @Setter
    private static ProcessModelParser PROCESS_MODEL_PARSER;


    private ProcessService processService;

    private RuntimeService runtimeService;

    private TaskService taskService;

    private TaskActorProvider taskActorProvider;

    private QueryService queryService;

    private Expression expression;


    public EasyFlowContext(ProcessModelParser processModelParser) {
        Assert.isNull(processModelParser, "Please implement the ProcessModelParser interface class");
        PROCESS_MODEL_PARSER = processModelParser;
    }

    /**
     * 注入默认流程模型解析器
     */
    public EasyFlowContext() {
        this(new DefaultProcessModelParser());
    }

    public static ProcessModel parseProcessModel(String content) {
        return PROCESS_MODEL_PARSER.parse(content);
    }

    /**
     * 流程 JSON 处理器，默认 jackson 实现
     * 使用其它json框架可在初始化时赋值该静态属性
     */
    @Setter
    private static FlowJsonHandler flowJsonHandler;

    public static <T> T fromJson(String jsonString, Class<T> clazz) {
        return getFlowJsonHandler().fromJson(jsonString, clazz);
    }

    public static String toJson(Object object) {
        return getFlowJsonHandler().toJson(object);
    }

    private static FlowJsonHandler getFlowJsonHandler() {
        if (ObjectUtil.isNull(flowJsonHandler)) {
            return defaultFlowJsonHandler;
        }
        return flowJsonHandler;
    }

    /**
     * 创建流程任务
     *
     * @param execution 执行对象
     * @param nodeModel 节点模型
     * @return true 执行成功  false 执行失败
     */
    public boolean createTask(NodeModel nodeModel,Execution execution) {
        this.getTaskService().createTask(nodeModel, execution);
        return true;
    }

    public ProcessService getProcessService() {
        Assert.isTrue(ObjectUtil.isNotEmpty(this.processService), "processService not config");
        return processService;
    }

    public void setProcessService(ProcessService processService) {
        this.processService = processService;
    }

    public RuntimeService getRuntimeService() {
        Assert.isTrue(ObjectUtil.isNotEmpty(this.runtimeService), "runtimeService not config");
        return runtimeService;
    }

    public void setRuntimeService(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    public TaskService getTaskService() {
        Assert.isTrue(ObjectUtil.isNotEmpty(this.taskService), "taskService not config");
        return taskService;
    }

    public void setTaskService(TaskService taskService) {
        this.taskService = taskService;
    }

    public TaskActorProvider getTaskActorProvider() {
        Assert.isTrue(ObjectUtil.isNotEmpty(this.taskActorProvider), "taskActorProvider not config");
        return taskActorProvider;
    }

    public void setTaskActorProvider(TaskActorProvider taskActorProvider) {
        this.taskActorProvider = taskActorProvider;
    }

    public static void setFlowJsonHandler(FlowJsonHandler flowJsonHandler) {
        EasyFlowContext.flowJsonHandler = flowJsonHandler;
    }

    public QueryService getQueryService() {
        Assert.isTrue(ObjectUtil.isNotEmpty(this.queryService), "queryService not config");
        return queryService;
    }

    public void setQueryService(QueryService queryService) {
        this.queryService = queryService;
    }

    public Expression getExpression() {
        return expression;
    }

    public void setExpression(Expression expression) {
        this.expression = expression;
    }
}
