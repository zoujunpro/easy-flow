package com.easyflow.config;


import com.easyflow.engine.*;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.handler.SeedDuplicateCopyHandler;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.impl.DefaultInstanceListener;
import com.easyflow.engine.impl.DefaultTaskListener;
import com.easyflow.engine.impl.FlowEngineServiceImpl;
import com.easyflow.engine.impl.SpelExpression;
import com.easyflow.engine.listener.InstanceListener;
import com.easyflow.engine.listener.TaskListener;
import com.easyflow.mybatis.mapper.*;
import com.easyflow.mybatis.service.ProcessServiceImpl;
import com.easyflow.mybatis.service.QueryServiceImpl;
import com.easyflow.mybatis.service.RuntimeServiceImpl;
import com.easyflow.mybatis.service.TaskServiceImpl;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.easyflow.mybatis.mapper")
public class EasyFlowAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TaskService getTaskService(FlowHisTaskTbMapper flowHisTaskTbMapper,
                                      FlowTaskTbMapper flowTaskTbMapper,
                                      FlowHisTaskActorTbMapper flowHisTaskActorTbMapper,
                                      FlowTaskActorTbMapper flowTaskActorTbMapper,
                                      FlowHisCommitTbMapper flowHisCommitTbMapper,
                                      FlowInstanceTbMapper flowInstanceTbMapper,
                                      FlowHisInstanceTbMapper flowHisInstanceTbMapper,
                                      @Autowired(required = false) TaskListener taskListener) {
        return new TaskServiceImpl(flowHisTaskTbMapper, flowTaskTbMapper, flowHisTaskActorTbMapper, flowTaskActorTbMapper, flowHisCommitTbMapper, flowInstanceTbMapper, flowHisInstanceTbMapper, taskListener);
    }

    @Bean
    @ConditionalOnMissingBean
    public RuntimeService getRuntimeService(FlowExtInstanceTbMapper flowExtInstanceTbMapper,
                                            FlowInstanceTbMapper flowInstanceTbMapper,
                                            FlowHisInstanceTbMapper flowHisInstanceTbMapper,
                                            QueryService queryService,
                                            TaskService taskService,
                                            @Autowired(required = false) InstanceListener instanceListener,
                                            FlowHisCommitTbMapper flowHisCommitTbMapper) {
        return new RuntimeServiceImpl(flowExtInstanceTbMapper, flowInstanceTbMapper, flowHisInstanceTbMapper, queryService, taskService, instanceListener, flowHisCommitTbMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public ProcessService getProcessService(FlowProcessTbMapper flowProcessTbMapper) {
        return new ProcessServiceImpl(flowProcessTbMapper);
    }


    @Bean
    @ConditionalOnMissingBean
    public QueryService getQueryService(FlowTaskTbMapper flowTaskTbMapper,
                                        FlowInstanceTbMapper flowInstanceTbMapper,
                                        FlowHisTaskTbMapper flowHisTaskTbMapper,
                                        FlowHisInstanceTbMapper flowHisInstanceTbMapper,
                                        FlowTaskActorTbMapper flowTaskActorTbMapper,
                                        FlowHisTaskActorTbMapper flowHisTaskActorTbMapper,
                                        FlowExtInstanceTbMapper flowExtInstanceTbMapper,
                                        FlowHisCommitTbMapper flowHisCommitTbMapper) {
        return new QueryServiceImpl(flowTaskTbMapper,
                flowInstanceTbMapper,
                flowHisTaskTbMapper,
                flowHisInstanceTbMapper,
                flowTaskActorTbMapper,
                flowHisTaskActorTbMapper,
                flowExtInstanceTbMapper, flowHisCommitTbMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public Expression getExpression() {
        return new SpelExpression();
    }

    @Bean
    @ConditionalOnMissingBean
    public DefaultInstanceListener getDefaultInstanceListener() {
        return new DefaultInstanceListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public DefaultTaskListener getDefaultTaskListener() {
        return new DefaultTaskListener();
    }


    @Bean
    @ConditionalOnMissingBean
    public EasyFlowContext getEasyFlowContext(ProcessService processService,
                                              RuntimeService runtimeService,
                                              TaskService taskService,
                                              @Autowired(required = false) TaskActorProvider taskActorProvider,
                                              QueryService queryService,
                                              Expression expression,
                                              FlowEngineService flowEngineService,
                                              @Autowired(required = false) SeedDuplicateCopyHandler seedDuplicateCopyHandler) {
        EasyFlowContext easyFlowContext = new EasyFlowContext(seedDuplicateCopyHandler, taskActorProvider);
        easyFlowContext.setProcessService(processService);
        easyFlowContext.setRuntimeService(runtimeService);
        easyFlowContext.setTaskService(taskService);
        easyFlowContext.setQueryService(queryService);
        easyFlowContext.setExpression(expression);
        return easyFlowContext.build(flowEngineService);
    }

    @Bean
    @ConditionalOnMissingBean
    public FlowEngineService getFlowEngineService() {
        return new FlowEngineServiceImpl();
    }


}
