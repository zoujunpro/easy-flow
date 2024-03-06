package com.easyflow.engine.core;

import com.easyflow.engine.model.NodeActor;
import lombok.Data;

@Data
public class FlowActor {


    /**
     * 租户ID
     */
    private String tenantId;
    /**
     * 执行人ID
     */
    private String createId;
    /**
     * 执行人名称
     */
    private String createName;

    /***
     * 头像地址
     */
    private String url;
    public static FlowActor of(String tenantId, String createId, String createName) {
        FlowActor flowActor = new FlowActor();
        flowActor.createId = createId;
        flowActor.createName = createName;
        flowActor.tenantId = tenantId;
        return flowActor;
    }

    public static FlowActor of(String tenantId) {
        FlowActor flowActor = new FlowActor();
        flowActor.createId = "system";
        flowActor.createName = "系统";
        flowActor.tenantId = tenantId;
        return flowActor;
    }

    public static FlowActor of(String tenantId, NodeActor nodeActor) {
        FlowActor flowActor = new FlowActor();
        flowActor.createId = nodeActor.getId();
        flowActor.createName = nodeActor.getName();
        flowActor.tenantId = tenantId;
        return flowActor;
    }

}
