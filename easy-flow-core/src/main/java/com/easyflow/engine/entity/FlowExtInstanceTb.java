package com.easyflow.engine.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @TableName flow_ext_instance_tb
 */
@Data
@TableName(value = "flow_ext_instance_tb")
public class FlowExtInstanceTb implements Serializable {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 流程定义ID
     */
    private Long processId;
    /**
     * 流程实例ID
     */
    private Long instanceId;

    /**
     * 流程模型定义JSON内容
     */
    private String modelContent;


    private static final long serialVersionUID = 1L;


    public static FlowExtInstanceTb of(FlowHisInstanceTb flowHisInstanceTb,String modelContent) {
        FlowExtInstanceTb flowExtInstanceTb = new FlowExtInstanceTb();
        flowExtInstanceTb.setTenantId(flowHisInstanceTb.getTenantId());
        flowExtInstanceTb.setProcessId(flowHisInstanceTb.getProcessId());
        flowExtInstanceTb.setInstanceId(flowHisInstanceTb.getId());
        flowExtInstanceTb.setModelContent(modelContent);
         return flowExtInstanceTb;
    }




}