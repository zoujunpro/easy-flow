package com.easyflow.engine.model;

import lombok.Data;

@Data
public class NodeActor {
    /**
     * 主键ID
     */
    private String id;
    /**
     * 名称
     */
    private String name;

    public NodeActor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public NodeActor() {
    }
}
