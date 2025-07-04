package com.easyflow.engine;

import com.easyflow.engine.core.EasyFlowContext;
import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowInstanceTb;
import com.easyflow.engine.model.NodeModel;
import com.easyflow.engine.model.SelfFlowActor;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public interface FlowEngineService {

    /**
     * 根据Configuration对象配置实现类
     *
     * @param config 全局配置对象
     * @return FlowLongEngine 流程引擎
     */
    FlowEngineService configure(EasyFlowContext config);

    EasyFlowContext getContext();

    default ProcessService getProcessService() {
        return getContext().getProcessService();
    }

    default TaskService getTaskService() {
        return getContext().getTaskService();
    }

    default RuntimeService getRuntimeService() {
        return getContext().getRuntimeService();
    }

    default QueryService getQueryService() {
        return getContext().getQueryService();
    }

    Optional<FlowInstanceTb> startInstanceByProcessId(Long processId, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier,String instanceName,String businessKey);

    default Optional<FlowInstanceTb> startInstanceByProcessId(Long processId, FlowActor flowActor, Map<String, Object> args,String instanceName,String businessKey) {
        return startInstanceByProcessId(processId, flowActor, args, null,instanceName,businessKey);
    }

    Optional<FlowInstanceTb> startInstanceByProcessKey(String processKey, Integer version, FlowActor flowActor, Map<String, Object> args, Supplier<List<SelfFlowActor>> supplier,String instanceName,String businessKey);

    default Optional<FlowInstanceTb> startInstanceByProcessKey(String processKey, Integer version, FlowActor flowActor, Map<String, Object> args,String instanceName,String businessKey) {
        return startInstanceByProcessKey(processKey, version, flowActor, args, null,instanceName,businessKey);
    }

    boolean executeTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks);

    boolean rejectTask(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks);

    List<NodeModel> findInstanceNodeModelList(Long instanceId, Map<String, Object> args);

    List<NodeModel> findProcessNodeModelList(Long processId, Map<String, Object> args, FlowActor flowActor);

    List<String> findCanApplyList(Long processId);


    boolean executeBack(Long instanceId, FlowActor flowActor, Map<String, Object> args, String remarks);

}
