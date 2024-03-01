package com.easyflow.engine.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SelfFlowActor {

    private String nodeId;

    /**
     * 参与成员
     */
    private List<NodeActor> nodeActorList=new ArrayList<>();
}
