package com.easyflow;


import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.UseScope;
import com.easyflow.engine.handler.TaskActorProvider;
import com.easyflow.engine.model.NodeActor;
import com.easyflow.engine.model.NodeModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class SpringTestMain {
    public static void main(String[] args) {
        SpringApplication.run(SpringTestMain.class, args);
    }

    @Bean
    @ConditionalOnMissingBean
    public TaskActorProvider taskActorProvider() {
        return new TaskActorProvider() {
            @Override
            public List<FlowActor> getNodeActorUserList(NodeModel nodeModel, String applyUserId, NodeActor nodeActor) {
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
                if (NodeType.start.getValue() == nodeModel.getNodeType()) {
                    if (nodeModel.getUseScope() == UseScope.all.getValue()) {
                        return true;
                    }
                }
                return true;
            }
        };
    }
}
