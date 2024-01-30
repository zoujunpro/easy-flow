package com.easyflow.engine.entity;

import com.easyflow.engine.core.FlowActor;
import lombok.Data;

import java.util.Date;

@Data
public class FlowEntity {
    /**
     * 租户ID
     */
    protected String tenantId;

    /**
     * 参与人ID
     */
    protected String createId;

    /**
     * 参与人名称
     */
    protected String createName;

    /**
     * 创建时间
     */
    protected Date createTime;

    public void setFlowCreator(FlowActor flowActor) {
        this.tenantId = flowActor.getTenantId();
        this.createId = flowActor.getCreateId();
        this.createName = flowActor.getCreateName();
    }
}
