package com.easyflow.engine.handler;

import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.model.NodeActor;
import com.easyflow.engine.model.NodeModel;

import javax.xml.soap.Node;
import java.util.List;

public interface TaskActorProvider {

    List<FlowActor> getNodeActorUserList(NodeModel nodeModel, String applyUserId, NodeActor applyAdmin);

    boolean isAllowed(NodeModel nodeModel, FlowActor flowActor);
}
