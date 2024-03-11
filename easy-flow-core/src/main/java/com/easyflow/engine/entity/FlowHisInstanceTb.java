package com.easyflow.engine.entity;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.enums.InstanceState;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName flow_his_instance_tb
 */
@Data
@TableName(value = "flow_his_instance_tb")
public class FlowHisInstanceTb extends FlowEntity implements Serializable {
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
     * 优先级
     */
    private Integer priority;

    /**
     * 流程实例编号
     */
    private String instanceNo;

    /**
     * 业务KEY
     */
    private String businessKey;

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
     * 处理耗时
     */
    private Long duration;

    private Date endTime;

    /**
     * 1审批中，
     * 2审批通过，
     * 3审批拒绝，
     * 4撤销审批，
     * 5超时结束
     */
    private Integer instanceState;

    private String instanceName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


    public static FlowHisInstanceTb of(FlowInstanceTb instanceTb, InstanceState instanceState) {
        FlowHisInstanceTb his = new FlowHisInstanceTb();
        his.id = instanceTb.getId();
        his.tenantId = instanceTb.getTenantId();
        his.createId = instanceTb.getCreateId();
        his.createName = instanceTb.getCreateName();
        his.createTime = instanceTb.getCreateTime();
        his.processId = instanceTb.getProcessId();
        his.parentInstanceId = instanceTb.getParentInstanceId();
        his.priority = instanceTb.getPriority();
        his.currentNodeName = instanceTb.getCurrentNodeName();
        his.currentNodeId = instanceTb.getCurrentNodeId();
        his.instanceNo = instanceTb.getInstanceNo();
        his.businessKey = instanceTb.getBusinessKey();
        his.variable = instanceTb.getVariable();
        his.expireTime = instanceTb.getExpireTime();
        his.lastUpdateName = instanceTb.getLastUpdateName();
        his.lastUpdateTime = instanceTb.getLastUpdateTime();
        his.instanceState = instanceState.getValue();
        his.instanceName = instanceTb.getInstanceName();
        if (InstanceState.active != instanceState) {
            his.calculateDuration();
        }
        return his;
    }

    /**
     * 计算流程实例处理耗时
     */
    public void calculateDuration() {
        this.endTime = DateUtil.date();
        this.duration = DateUtil.between(this.createTime, this.endTime, DateUnit.MINUTE);
    }
}