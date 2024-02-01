package com.easyflow.engine.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName flow_his_commit_tb
 */
@Data
@TableName(value ="flow_his_commit_tb")
public class FlowHisCommitTb extends FlowEntity implements Serializable {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * 类型
     */
    private String type;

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



    private static final long serialVersionUID = 1L;


}