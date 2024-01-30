package com.easyflow.engine.entity;

import lombok.Data;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 
 * @TableName flow_ext_instance_tb
 */
@Data
@TableName(value ="flow_ext_instance_tb")
public class FlowExtInstanceTb implements Serializable {
    /**
     * 主键ID
     */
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


}