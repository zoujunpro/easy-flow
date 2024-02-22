package com.easyflow.mybatis.service;

import cn.hutool.core.collection.CollectionUtil;
import com.easyflow.mybatis.mapper.FlowProcessTbMapper;
import com.easyflow.engine.ProcessService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.enums.ProcessState;
import com.easyflow.engine.model.ProcessModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.List;

@Slf4j
public class ProcessServiceImpl implements ProcessService {

    private final FlowProcessTbMapper flowProcessTbMapper;

    public ProcessServiceImpl(FlowProcessTbMapper flowProcessTbMapper) {
        this.flowProcessTbMapper = flowProcessTbMapper;
    }

    /**
     * 根据主键ID获取流程定义对象
     *
     * @param id 流程定义id
     * @return Process 流程定义对象
     */
    @Override
    public FlowProcessTb getProcessById(Long id) {
        FlowProcessTb flowProcessTb = flowProcessTbMapper.selectById(id);
        Assert.notNull(flowProcessTb, " process id [" + id + "] not exist");
        return flowProcessTb;
    }


    /**
     * 根据流程名称或版本号查找流程定义对象
     *
     * @param processKey 流程定义key
     * @param version    版本号
     * @return {@link FlowProcessTb}
     */
    @Override
    public FlowProcessTb getProcessByVersion(String processKey, Integer version) {
        List<FlowProcessTb> flowPList = flowProcessTbMapper.selectAllByProcessKeyAndProcessVersionAndTenantIdOrderByProcessVersionDesc(processKey, version, null);
        Assert.isTrue(CollectionUtil.isEmpty(flowPList), "process key [" + processKey + "] does not exist");
        return null;
    }

    /**
     * 根据 流程定义jsonString 部署流程定义
     *
     * @param jsonString 流程定义json字符串
     * @param flowActor  流程任务部署者
     * @param repeat     是否重复部署 true 存在版本+1 新增一条记录  false 存在流程直接返回
     * @return 流程定义ID
     */
    @Override
    public Long deploy(String jsonString, FlowActor flowActor, boolean repeat) {
        Assert.notNull(jsonString,"not process model data");
        ProcessModel processModel = EasyFlowContext.parseProcessModel(jsonString);
        List<FlowProcessTb> flowProcessTbList = flowProcessTbMapper.selectAllByProcessKeyAndProcessVersionAndTenantIdOrderByProcessVersionDesc(processModel.getProcessKey(), null, flowActor.getTenantId());
        if (CollectionUtil.isNotEmpty(flowProcessTbList)) {
            FlowProcessTb flowProcessTb = flowProcessTbList.get(0);
            return redeploy(flowProcessTb.getId(), jsonString, flowProcessTb.getProcessVersion(), repeat);
        }
        /*
         * 新添加一个流程，初始版本为1
         */
        FlowProcessTb process = FlowProcessTb.of(flowActor, processModel, jsonString);
        Assert.isTrue(flowProcessTbMapper.insert(process)>0, "Failed to save the deployment process");
        return process.getId();
    }

    /**
     * 根据 流程定义jsonString 重新部署流程定义
     *
     * @param id             流程定义id
     * @param jsonString     流程定义json字符串
     * @param processVersion 流程版本
     * @param repeat         是否重复部署 true 存在版本+1 新增一条记录  false 存在流程更新后返回
     * @return 成功 返回流程ID
     */
    private Long redeploy(Long id, String jsonString, int processVersion, boolean repeat) {
        FlowProcessTb process = flowProcessTbMapper.selectById(id);
        Assert.notNull(process);
        ProcessModel processModel = EasyFlowContext.parseProcessModel(jsonString);
        process.setProcessKey(processModel.getProcessKey());
        process.setProcessName(processModel.getProcessName());
        process.setRemark(processModel.getRemark());
        process.setInstanceUrl(processModel.getInstanceUrl());
        if (!repeat) {
            process.setProcessVersion(processVersion);
            Assert.isTrue(flowProcessTbMapper.updateById(process.formatModelContent(jsonString)) > 0, "Failed to update the deployment process");
        } else {
            process.setProcessVersion(processVersion + 1);
            process.setId(null);
            Assert.isTrue(flowProcessTbMapper.insert(process.formatModelContent(jsonString)) > 0, "Failed to save the deployment process");
        }
        return process.getId();

    }


    /**
     * 卸载指定的定义流程，更新为未启用状态
     *
     * @param id 流程定义ID
     * @return true 成功 false 失败
     */
    @Override
    public boolean undeploy(Long id) {
        FlowProcessTb process = new FlowProcessTb();
        process.setId(id);
        process.setProcessState(ProcessState.inactive.getValue());
        return flowProcessTbMapper.updateById(process) > 0;
    }
}
