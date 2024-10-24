package com.easyflow.engine.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.Execution;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.enums.ProcessState;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.ProcessModel;
import lombok.Data;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * 流程定义表
 *
 * @TableName flow_process_tb
 */
@Data
@TableName(value = "flow_process_tb")
public class FlowProcessTb extends FlowEntity implements Serializable {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 流程定义 key 唯一标识
     */
    private String processKey;

    /**
     * 流程定义名称
     */
    private String processName;

    /**
     * 流程图标地址
     */
    private String processIcon;

    /**
     * 流程类型
     */
    private String processType;

    /**
     * 流程版本，默认 1
     */
    private Integer processVersion;

    /**
     * 实例地址
     */
    private String instanceUrl;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 使用范围 0，全员 1，指定人员（业务关联）2指定角色 3指定部门，4均不可提交
     */
    private Integer useScope;

    /**
     * 流程状态 0，未发布 1，已发布
     */
    private Integer processState;

    /**
     * 流程模型定义JSON内容
     */
    private String modelContent;

    /**
     * 排序
     */
    private Integer sort;

    private static final long serialVersionUID = 1L;


    /**
     * 格式化 JSON 模型内容
     */
    public FlowProcessTb formatModelContent(String modelContent) {
        this.modelContent = EasyFlowContext.toJson(EasyFlowContext.fromJson(modelContent, ProcessModel.class));
        return this;
    }

    public ProcessModel model() {
        String modelContent = this.getModelContent();
        Assert.notNull(modelContent, "The process modelContent is Empty.");
        return EasyFlowContext.parseProcessModel(modelContent);
    }

    public static FlowProcessTb of(FlowActor flowActor, ProcessModel processModel, String jsonString) {
        FlowProcessTb process = new FlowProcessTb();
        process.setProcessIcon("");

        process.setProcessType("");
        process.setRemark("");
        process.setSort(0);
        process.setProcessVersion(1);
        process.setProcessState(ProcessState.active.getValue());
        process.setProcessKey(processModel.getProcessKey());
        process.setProcessName(processModel.getProcessName());
        process.setInstanceUrl(processModel.getInstanceUrl());
        process.setUseScope(processModel.getNodeConfig().getUseScope());
        process.setFlowCreator(flowActor);
        process.setCreateTime(DateUtil.date());
        return process.formatModelContent(jsonString);
    }

    public Optional<FlowInstanceTb> executeStartModel(EasyFlowContext easyFlowContext, Map<String, Object> args, FlowActor flowActor, Function<NodeModel, FlowInstanceTb> function) {
        FlowInstanceTb flowInstanceTb = null;
        if (null != this.modelContent) {
            ProcessModel processModel = this.model();
            NodeModel nodeModel = processModel.getNodeConfig();
            Assert.notNull(nodeModel, "流程定义[processName=" + this.processName + ", processVersion=" + this.processVersion + "]没有开始节点");
            //进行权限判断
            Assert.isTrue(easyFlowContext.getTaskActorProvider().isAllowed(nodeModel, flowActor), "no permission to execute task【" + nodeModel.getNodeName() + "】");
            //创建模型实例
            flowInstanceTb = function.apply(nodeModel);

            //刷新模型数据（有自定义执行人）
            FlowExtInstanceTb flowExtInstanceTb = easyFlowContext.getQueryService().getFlowExtInstanceByInstanceId(flowInstanceTb.getId());
            formatModelContent(flowExtInstanceTb.getModelContent());
            //创建首个审批任务并执行
            easyFlowContext.createTask(this.model().getNodeConfig(), new Execution(args, flowActor, flowInstanceTb, this.model(), easyFlowContext));

        }
        //返回数据
        return Optional.ofNullable(flowInstanceTb);
    }
}