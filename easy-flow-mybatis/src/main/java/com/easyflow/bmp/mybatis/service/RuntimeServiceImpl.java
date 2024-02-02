package com.easyflow.bmp.mybatis.service;

import cn.hutool.core.date.DateUtil;
import com.easyflow.bmp.mybatis.mapper.FlowExtInstanceTbMapper;
import com.easyflow.bmp.mybatis.mapper.FlowHisInstanceTbMapper;
import com.easyflow.bmp.mybatis.mapper.FlowInstanceTbMapper;
import com.easyflow.engine.ProcessService;
import com.easyflow.engine.RuntimeService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowExtInstanceTb;
import com.easyflow.engine.entity.FlowHisInstanceTb;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.model.NodeModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.Map;
import java.util.function.Supplier;

@Slf4j
public class RuntimeServiceImpl implements RuntimeService {

    private final FlowExtInstanceTbMapper flowExtInstanceTbMapper;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    public RuntimeServiceImpl(FlowExtInstanceTbMapper flowExtInstanceTbMapper, FlowInstanceTbMapper flowInstanceTbMapper, FlowHisInstanceTbMapper flowHisInstanceTbMapper) {
        this.flowExtInstanceTbMapper = flowExtInstanceTbMapper;
        this.flowInstanceTbMapper = flowInstanceTbMapper;
        this.flowHisInstanceTbMapper = flowHisInstanceTbMapper;
    }


    @Override
    public FlowInstanceTb createInstance(FlowProcessTb flowProcessTb, FlowActor flowActor, Map<String, Object> args, NodeModel nodeModel, Supplier<FlowInstanceTb> supplier) {
        FlowInstanceTb flowInstance = null;
        if (null != supplier) {
            flowInstance = supplier.get();
        }
        if (null == flowInstance) {
            flowInstance = new FlowInstanceTb();
        }
        flowInstance.setFlowCreator(flowActor);
        flowInstance.setLastUpdateName(null);
        flowInstance.setCurrentNodeName(nodeModel.getNodeName());
        flowInstance.setCurrentNodeId(nodeModel.getNodeId());
        flowInstance.setLastUpdateTime(null);
        flowInstance.setProcessId(flowProcessTb.getId());
        flowInstance.setCreateTime(DateUtil.date());
        flowInstance.setVariable(EasyFlowContext.toJson(args));
        saveInstance(flowInstance, flowProcessTb.getModelContent());
        return flowInstance;
    }


    public void saveInstance(FlowInstanceTb flowInstanceTb, String modelContent) {
        // 保存流程实例
        flowInstanceTbMapper.insert(flowInstanceTb);

        // 保存历史实例设置为活的状态
        FlowHisInstanceTb flowHisInstanceTb = FlowHisInstanceTb.of(flowInstanceTb, InstanceState.active);
        flowHisInstanceTbMapper.insert(flowHisInstanceTb);

        FlowExtInstanceTb flowExtInstanceTb = FlowExtInstanceTb.of(flowHisInstanceTb, modelContent);
        flowExtInstanceTbMapper.insert(flowExtInstanceTb);
    }

    @Override
    public boolean complete(Long instanceId, InstanceState instanceState) {
        FlowInstanceTb flowInstanceTb = flowInstanceTbMapper.selectById(instanceId);
        Assert.notNull(flowInstanceTb, "instance not exist");
        flowInstanceTbMapper.deleteById(flowInstanceTb);
        FlowHisInstanceTb flowHisInstanceTb = flowHisInstanceTbMapper.selectById(instanceId);
        flowHisInstanceTb.setId(flowInstanceTb.getId());
        flowHisInstanceTb.setInstanceState(instanceState.getValue());
        flowHisInstanceTb.calculateDuration();
        flowHisInstanceTbMapper.updateById(flowHisInstanceTb);


        return false;
    }
}
