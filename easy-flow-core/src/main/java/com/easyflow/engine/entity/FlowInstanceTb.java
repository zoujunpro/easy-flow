package com.easyflow.engine.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.enums.InstanceState;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 流程实例表
 *
 * @TableName flow_instance_tb
 */
@Data
@TableName(value ="flow_instance_tb")
public class FlowInstanceTb extends FlowEntity implements Serializable {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 流程定义ID
     */
    private Long processId;

    /**
     * 父流程实例ID
     */
    private Long parentInstanceId;

    /**
     * 变量json
     */
    private String variable;
    /**
     * 当前所在节点
     */
    private String currentNodeId;
    /**
     * 当前所在节点
     */
    private String currentNodeName;

    /**
     * 期望完成时间
     */
    private Date expireTime;

    /**
     * 上次更新人
     */
    private String lastUpdateName;

    /**
     * 上次更新时间
     */
    private Date lastUpdateTime;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 1审批中，
     * 2审批通过，
     * 3审批拒绝，
     * 4撤销审批，
     * 5超时结束
     */
    private Integer instanceState;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 流程实例编号
     */
    private String instanceNo;

    /**
     * 业务KEY
     */
    private String businessKey;

    private String instanceName;


    private static final long serialVersionUID = 1L;



}