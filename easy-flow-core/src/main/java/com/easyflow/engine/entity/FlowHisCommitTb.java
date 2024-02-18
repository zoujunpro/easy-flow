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

    private Long taskId;

    private String taskName;

    private String commitDesc;

    private String taskNodeId;


    private static final long serialVersionUID = 1L;

    public static FlowHisCommitTb of(FlowActor flowActor, FlowTaskTb flowTaskTb, Map<String, Object> args, TaskState taskState) {
        CommitType commitType = CommitType.getCommitType(taskState.getValue(), flowTaskTb.getTaskType());
        Assert.notNull(commitType,"commitType error");
        FlowHisCommitTb flowHisCommitTb = new FlowHisCommitTb();
        flowHisCommitTb.setMessage(EasyFlowContext.toJson(args));
        flowHisCommitTb.setInstanceId(flowTaskTb.getInstanceId());
        flowHisCommitTb.setTaskId(flowTaskTb.getId());
        flowHisCommitTb.setCreateTime(DateUtil.date());
        flowHisCommitTb.setTaskName(flowTaskTb.getTaskName());
        flowHisCommitTb.setTenantId(flowTaskTb.getTenantId());
        if (flowActor != null) {
            flowHisCommitTb.setFlowCreator(flowActor);
        }
        flowHisCommitTb.setCommitType(commitType.getType());
        flowHisCommitTb.setCommitDesc(commitType.getDesc());
        flowHisCommitTb.setTaskNodeId(flowTaskTb.getTaskNodeId());
        return flowHisCommitTb;
    }
}