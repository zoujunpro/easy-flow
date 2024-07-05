package com.easyflow.engine.core;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.easyflow.engine.*;
import com.easyflow.engine.handler.FlowJsonHandler;
import com.easyflow.engine.handler.SeedDuplicateCopyHandler;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.impl.DefaultFlowJsonHandler;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import com.easyflow.engine.impl.DefaultProcessModelParser;
import lombok.Data;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;


@Data
@Slf4j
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

    private SeedDuplicateCopyHandler seedDuplicateCopyHandler;


    public EasyFlowContext(ProcessModelParser processModelParser,SeedDuplicateCopyHandler seedDuplicateCopyHandler,TaskActorProvider taskActorProvider) {
        Assert.notNull(processModelParser, "Please implement the ProcessModelParser interface class");
        PROCESS_MODEL_PARSER = processModelParser;
        this.taskActorProvider=taskActorProvider;
        this.seedDuplicateCopyHandler=seedDuplicateCopyHandler;
    }

    /**
     * 注入默认流程模型解析器
     */
    public EasyFlowContext(SeedDuplicateCopyHandler seedDuplicateCopyHandler,TaskActorProvider taskActorProvider) {
        this(new DefaultProcessModelParser(),seedDuplicateCopyHandler,taskActorProvider);
    }

    public static ProcessModel parseProcessModel(String content) {
        return PROCESS_MODEL_PARSER.parse(content);
    }

    public static ProcessModel parseProcessModelNoBuildParent(String content) {
        return PROCESS_MODEL_PARSER.parseNoBuildParent(content);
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
    public boolean createTask(NodeModel nodeModel, Execution execution) {
        this.getTaskService().createTask(nodeModel, execution);
        return true;
    }


    /**
     * 默认初始化流程引擎上下文
     *
     * @return { flowEngineService}
     */
    public EasyFlowContext build(FlowEngineService flowEngineService) {
        if (log.isInfoEnabled()) {
            log.info("EasyFlowContext start......");
        }
        /*
         * 由服务上下文返回流程引擎
         */
        Assert.notNull(flowEngineService, "Unable to discover implementation class for LongEngine");
        if (log.isInfoEnabled()) {
            log.info("EasyFlowContext be found:" + flowEngineService.getClass());
        }
        flowEngineService.configure(this);
        return this;
    }


    public boolean ifEndProcess(Long instanceId){
           return CollectionUtil.isEmpty(queryService.getTasksByInstanceId(instanceId));
    }


}
