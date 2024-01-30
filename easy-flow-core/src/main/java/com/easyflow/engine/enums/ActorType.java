package com.easyflow.engine.enums;

public enum ActorType {
    use(0),
    role(1),
    dept(2),
    ;
    public Integer value;

    ActorType(Integer value) {
        this.value = value;
    }
}
