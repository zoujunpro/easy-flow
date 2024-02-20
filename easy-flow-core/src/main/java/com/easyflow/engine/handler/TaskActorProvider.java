package com.easyflow.engine.handler;

import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.model.NodeModel;

import javax.xml.soap.Node;
import java.util.List;

public interface TaskActorProvider {

    List<FlowActor> getNodeActorUserList(NodeModel nodeModel,String applyUserId);

    boolean isAllowed(NodeModel nodeModel, FlowActor flowActor);
}
