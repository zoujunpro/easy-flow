package com.easyflow.engine.entity;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.TaskState;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 历史任务表
 *
 * @TableName flow_his_task_tb
 */
@Data
@TableName(value ="flow_his_task_tb")
public class FlowHisTaskTb extends FlowTaskTb implements Serializable {


    /**
     * 调用外部流程定义ID
     */
    private Long callProcessId;
    /**
     * 调用外部流程实例ID
     */
    private Long callInstanceId;

    /**
     * 已阅 0，否 1，是
     */
    private Integer viewed;
    /**
     * 任务完成时间
     */
    private Date finishTime;

    /**
     * 任务状态 0，活动 1，结束 2，拒绝 3，超时 4，终止  5，跳转
     */
    private Integer taskState;
    /**
     * 处理耗时
     */
    private Long duration;

    private String assignorName;


    private static final long serialVersionUID = 1L;


    public static FlowHisTaskTb of(FlowTaskTb flowTaskTb, TaskState taskState) {
        FlowHisTaskTb flowHisTaskTb = new FlowHisTaskTb();
        flowHisTaskTb.setInstanceId(flowTaskTb.getInstanceId());
        flowHisTaskTb.setParentTaskId(flowTaskTb.getParentTaskId());
        flowHisTaskTb.setCallProcessId(null);
        flowHisTaskTb.setCallInstanceId(flowTaskTb.getInstanceId());
        flowHisTaskTb.setTenantId(flowTaskTb.getTenantId());
        flowHisTaskTb.setCreateId(flowTaskTb.getCreateId());
        flowHisTaskTb.setCreateName(flowTaskTb.getCreateName());
        flowHisTaskTb.setCreateTime(flowTaskTb.getCreateTime());
        flowHisTaskTb.setTaskName(flowTaskTb.getTaskName());
        flowHisTaskTb.setDisplayName(flowTaskTb.getDisplayName());
        flowHisTaskTb.setTaskType(flowTaskTb.getTaskType());
        flowHisTaskTb.setPerformType(flowTaskTb.getPerformType());
        flowHisTaskTb.setActionUrl(flowTaskTb.getActionUrl());
        flowHisTaskTb.setVariable(flowTaskTb.getVariable());
        flowHisTaskTb.setAssignorId(flowTaskTb.getAssignorId());
        flowHisTaskTb.setRemindTime(flowTaskTb.getRemindTime());
        flowHisTaskTb.setRemindRepeat(flowTaskTb.getRemindRepeat());
        flowHisTaskTb.setViewed(null);
        flowHisTaskTb.setTaskState(taskState.getValue());
        flowHisTaskTb.setTaskNodeId(flowTaskTb.getTaskNodeId());
        flowHisTaskTb.setSort(flowTaskTb.getSort());
        flowHisTaskTb.setApprovalType(flowHisTaskTb.getApprovalType());
        flowHisTaskTb.setTerm(flowHisTaskTb.getTerm());
        flowHisTaskTb.setTermMode(flowTaskTb.getTermMode());
        flowHisTaskTb.calculateDuration();
        return flowHisTaskTb;
    }

    /**
     * 计算流程实例处理耗时
     */
    public void calculateDuration() {
        this.finishTime = DateUtil.date();
        this.duration = DateUtil.between(this.createTime, this.finishTime, DateUnit.SECOND);
    }


}