package com.easyflow.bmp.mybatis.service;

import cn.hutool.core.date.DateUtil;
import com.easyflow.bmp.mybatis.mapper.FlowHisInstanceTbMapper;
import com.easyflow.bmp.mybatis.mapper.FlowInstanceTbMapper;
import com.easyflow.engine.ProcessService;
import com.easyflow.engine.RuntimeService;
import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowHisInstanceTb;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.enums.InstanceState;
import com.easyflow.engine.model.NodeModel;

import java.util.Map;
import java.util.function.Supplier;

public class RuntimeServiceImpl implements RuntimeService {

    private final ProcessService processService;

    private final FlowInstanceTbMapper flowInstanceTbMapper;

    private final FlowHisInstanceTbMapper flowHisInstanceTbMapper;

    public RuntimeServiceImpl(ProcessService processService, FlowInstanceTbMapper flowInstanceTbMapper, FlowHisInstanceTbMapper flowHisInstanceTbMapper) {
        this.processService = processService;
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
        flowInstance.setVariable(EasyFlowContext.toJson(args));
        saveInstance(flowInstance);
        return flowInstance;
    }

    public void saveInstance(FlowInstanceTb flowInstanceTb) {
        // 保存流程实例
        flowInstanceTbMapper.insert(flowInstanceTb);

        // 保存历史实例设置为活的状态
        FlowHisInstanceTb flowHisInstanceTb = FlowHisInstanceTb.of(flowInstanceTb, InstanceState.active);
        flowHisInstanceTbMapper.insert(flowHisInstanceTb);

        // 流程实例监听器通知
        // todo

    }

    @Override
    public FlowInstanceTb timeout(Long instanceId, FlowActor flowActor) {
        return null;
    }

    @Override
    public FlowInstanceTb revoke(Long instanceId, FlowActor flowActor) {
        return null;
    }

    @Override
    public FlowInstanceTb reject(Long instanceId, FlowActor flowActor) {
        return null;
    }

    @Override
    public FlowInstanceTb complete(Long instanceId, FlowActor flowActor) {
        return null;
    }
}
