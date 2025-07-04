package com.easyflow.engine.handler;

import com.easyflow.engine.core.FlowActor;

import java.util.List;

/**
 * 抄送通知接口
 */
public interface DuplicateCopyHandler {
    void handle(List<FlowActor> flowActorList,Long instanceId,String businessKey);
}
