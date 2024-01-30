package com.easyflow.engine.core;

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
}
