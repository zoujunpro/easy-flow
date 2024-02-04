package com.easyflow;


import com.easyflow.config.EasyFlowAutoConfiguration;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.model.NodeModel;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
@Import(EasyFlowAutoConfiguration.class)
public class SpringTestMain {
    public static void main(String[] args) {
        SpringApplication.run(SpringTestMain.class, args);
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
