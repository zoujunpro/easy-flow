package com.easyflow.engine;

import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.model.NodeModel;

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
    FlowInstanceTb createInstance(FlowProcessTb flowProcessTb, FlowActor flowActor, Map<String, Object> args, NodeModel nodeModel, Supplier<FlowInstanceTb> supplier);


    /***
     * 流程实例超时
     * @param instanceId
     * @param flowActor
     * @return
     */
    FlowInstanceTb timeout(Long instanceId, FlowActor flowActor);

    /***
     * 流程实例撤销
     * @param instanceId
     * @param flowActor
     * @return
     */
    FlowInstanceTb revoke(Long instanceId, FlowActor flowActor);


    /***
     * 流程实例审批拒绝
     * @param instanceId
     * @param flowActor
     * @return
     */
    FlowInstanceTb reject(Long instanceId, FlowActor flowActor);

    /***
     * 流程实例审批完成
     * @param instanceId
     * @param flowActor
     * @return
     */
    FlowInstanceTb complete(Long instanceId, FlowActor flowActor);
}
