package com.easyflow.engine.listener;

import com.easyflow.engine.enums.EventType;

import java.util.function.Supplier;

public interface EasyFlowListener<T> {
    void notify(EventType eventType, Supplier<T> supplier);
}
