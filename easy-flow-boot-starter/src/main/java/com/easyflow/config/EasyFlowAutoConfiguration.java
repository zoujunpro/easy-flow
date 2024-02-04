package com.easyflow.config;

import com.easyflow.engine.*;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.handler.TaskActorProvider;

import com.easyflow.bmp.mybatis.mapper.*;
import com.easyflow.bmp.mybatis.service.ProcessServiceImpl;
import com.easyflow.bmp.mybatis.service.QueryServiceImpl;
import com.easyflow.bmp.mybatis.service.RuntimeServiceImpl;
import com.easyflow.bmp.mybatis.service.TaskServiceImpl;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.impl.FlowEngineServiceImpl;
import com.easyflow.engine.impl.SpelExpression;
import com.easyflow.engine.model.NodeModel;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
@MapperScan("com.easyflow.bmp.mybatis.mapper")
public class EasyFlowAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TaskService getTaskService(FlowHisTaskTbMapper flowHisTaskTbMapper,
                                      FlowTaskTbMapper flowTaskTbMapper,
                                      FlowHisTaskActorTbMapper flowHisTaskActorTbMapper,
                                      FlowTaskActorTbMapper flowTaskActorTbMapper,
                                      FlowHisCommitTbMapper flowHisCommitTbMapper,
                                      FlowInstanceTbMapper flowInstanceTbMapper,
                                      FlowHisInstanceTbMapper flowHisInstanceTbMapper) {
        return new TaskServiceImpl(flowHisTaskTbMapper, flowTaskTbMapper, flowHisTaskActorTbMapper, flowTaskActorTbMapper, flowHisCommitTbMapper, flowInstanceTbMapper, flowHisInstanceTbMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public RuntimeService getRuntimeService(FlowExtInstanceTbMapper flowExtInstanceTbMapper,
                                            FlowInstanceTbMapper flowInstanceTbMapper,
                                            FlowHisInstanceTbMapper flowHisInstanceTbMapper,
                                            QueryService queryService,
                                            TaskService taskService,
                                            FlowHisCommitTbMapper flowHisCommitTbMapper) {
        return new RuntimeServiceImpl(flowExtInstanceTbMapper, flowInstanceTbMapper, flowHisInstanceTbMapper, queryService, taskService, flowHisCommitTbMapper);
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
                                        FlowHisTaskActorTbMapper flowHisTaskActorTbMapper, FlowExtInstanceTbMapper flowExtInstanceTbMapper) {
        return new QueryServiceImpl(flowTaskTbMapper,
                flowInstanceTbMapper,
                flowHisTaskTbMapper,
                flowHisInstanceTbMapper,
                flowTaskActorTbMapper,
                flowHisTaskActorTbMapper,
                flowExtInstanceTbMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public Expression getExpression() {
        return new SpelExpression();
    }

    @Bean
    @ConditionalOnMissingBean
    public EasyFlowContext getEasyFlowContext(ProcessService processService,
                                              RuntimeService runtimeService,
                                              TaskService taskService,
                                              TaskActorProvider taskActorProvider,
                                              QueryService queryService,
                                              Expression expression,
                                              FlowEngineService flowEngineService) {
        EasyFlowContext easyFlowContext = new EasyFlowContext();
        easyFlowContext.setProcessService(processService);
        easyFlowContext.setRuntimeService(runtimeService);
        easyFlowContext.setTaskService(taskService);
        easyFlowContext.setTaskActorProvider(taskActorProvider);
        easyFlowContext.setQueryService(queryService);
        easyFlowContext.setExpression(expression);
        return easyFlowContext.build(flowEngineService);
    }

    @Bean
    @ConditionalOnMissingBean
    public FlowEngineService getFlowEngineService() {
        return new FlowEngineServiceImpl();
    }


    @Bean
    @ConditionalOnMissingBean
    public TaskActorProvider taskActorProvider() {
        return new TaskActorProvider() {
            @Override
            public List<FlowActor> getNodeActorUserList(NodeModel nodeModel) {
                List<FlowActor> flowActorList = new ArrayList<>();
                FlowActor flowActor = new FlowActor();
                flowActor.setTenantId("1");
                flowActor.setCreateId("2");
                flowActor.setCreateName("李四");
                flowActorList.add(flowActor);
                return flowActorList;
            }

            @Override
            public boolean isAllowed(NodeModel nodeModel, FlowActor flowActor) {
                return true;
            }
        };
    }
}
