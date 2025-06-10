package com.easyflow.engine;

import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.SelfFlowActor;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public interface RuntimeService {


    /***
     * 创建流程实例ID
     * @param flowProcessTb
     * @param flowActor
     * @param args
     * @param supplier
     * @param nodeModel
     * @return
     */
    FlowInstanceTb createInstance(FlowProcessTb flowProcessTb, FlowActor flowActor, Map<String, Object> args, NodeModel nodeModel, Supplier<List<SelfFlowActor>> supplier, String instanceName);

    /***
     * 流程实例审批完成
     * @param instanceId
     * @return
     */
    boolean complete(Long instanceId, InstanceState instanceState);


    boolean revoke(Long instanceId, FlowActor flowActor, String remarks);

    boolean reject(Long instanceId, FlowActor flowActor, String remarks);

    boolean back(Long instanceId, FlowTaskTb currentFlowTaskTb, NodeModel parentNode, FlowActor flowActor, String remarks);
}
