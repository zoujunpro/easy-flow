package com.easyflow.engine.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.FlowActor;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 任务表
 *
 * @TableName flow_task_tb
 */
@Data
@TableName(value ="flow_task_tb")
public class FlowTaskTb extends FlowEntity implements Serializable {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 流程实例ID
     */
    private Long instanceId;

    /**
     * 父任务ID
     */
    private Long parentTaskId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务显示名称
     */
    private String displayName;

    /**
     * 任务类型
     */
    private Integer taskType;

    /**
     * 参与类型
     */
    private Integer performType;

    /**
     * 任务处理的url
     */
    private String actionUrl;

    /**
     * 变量json
     */
    private String variable;

    /**
     * 委托人ID
     */
    private String assignorId;

    /**
     * 委托人
     */
    private String assignor;

    /**
     * 任务期望完成时间
     */
    private Date expireTime;

    /**
     * 提醒时间
     */
    private Date remindTime;

    /**
     * 提醒次数
     */
    private Integer remindRepeat;

    private String taskNodeId;

    private Integer sort;

    private Integer approvalType;

    private Integer term;

    private Integer termMode;

    private static final long serialVersionUID = 1L;

    public FlowTaskTb cloneTask(FlowActor flowActor) {
        FlowTaskTb flowTaskTb = new FlowTaskTb();
        flowTaskTb.setInstanceId(this.instanceId);
        flowTaskTb.setParentTaskId(this.parentTaskId);
        flowTaskTb.setTaskName(this.taskName);
        flowTaskTb.setDisplayName(this.displayName);
        flowTaskTb.setTaskType(this.taskType);
        flowTaskTb.setPerformType(this.performType);
        flowTaskTb.setActionUrl(this.actionUrl);
        flowTaskTb.setVariable(this.variable);
        flowTaskTb.setAssignorId(this.assignorId);
        flowTaskTb.setAssignor(this.assignor);
        flowTaskTb.setExpireTime(this.expireTime);
        flowTaskTb.setRemindTime(this.remindTime);
        flowTaskTb.setRemindRepeat(this.remindRepeat);
        flowTaskTb.setTaskNodeId(this.taskNodeId);
        flowTaskTb.setSort(this.sort);
        flowTaskTb.setApprovalType(this.approvalType);
        flowTaskTb.setTerm(this.term);
        flowTaskTb.setTermMode(this.termMode);
        flowTaskTb.setTenantId(flowActor.getTenantId());
        flowTaskTb.setCreateId(flowActor.getCreateId());
        flowTaskTb.setCreateName(flowActor.getCreateName());
        flowTaskTb.setCreateTime(DateUtil.date());
        return flowTaskTb;
    }

}