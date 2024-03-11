package com.easyflow.engine.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.CommitType;
import com.easyflow.engine.enums.NodeType;
import com.easyflow.engine.enums.TaskState;
import lombok.Data;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @TableName flow_his_commit_tb
 */
@Data
@TableName(value = "flow_his_commit_tb")
public class FlowHisCommitTb extends FlowEntity implements Serializable {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 类型
     */
    private Integer commitType;

    /**
     * 提交信息
     */
    private String message;


    /**
     * 流程实例ID
     */
    private Long instanceId;

    private Long hisTaskId;

    private String taskName;

    private String commitDesc;

    private String taskNodeId;


    private static final long serialVersionUID = 1L;

    public static FlowHisCommitTb of(FlowActor flowActor, FlowHisTaskTb flowHisTaskTb, String remarks, TaskState taskState) {
        CommitType commitType = CommitType.getCommitType(taskState.getValue(), flowHisTaskTb.getTaskType());
        Assert.notNull(commitType,"commitType error");
        FlowHisCommitTb flowHisCommitTb = new FlowHisCommitTb();
        flowHisCommitTb.setMessage(remarks);
        flowHisCommitTb.setInstanceId(flowHisTaskTb.getInstanceId());
        flowHisCommitTb.setHisTaskId(flowHisTaskTb.getId());
        flowHisCommitTb.setCreateTime(DateUtil.date());
        flowHisCommitTb.setTaskName(flowHisTaskTb.getTaskName());
        flowHisCommitTb.setTenantId(flowHisTaskTb.getTenantId());
        if (flowActor != null) {
            flowHisCommitTb.setFlowCreator(flowActor);
        }
        flowHisCommitTb.setCommitType(commitType.getType());
        flowHisCommitTb.setCommitDesc(commitType.getDesc());
        flowHisCommitTb.setTaskNodeId(flowHisTaskTb.getTaskNodeId());
        return flowHisCommitTb;
    }
}