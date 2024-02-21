package com.easyflow.engine.listener;

import com.easyflow.engine.enums.EventType;

import java.util.function.Supplier;

public interface EasyFlowListener<T> {
    boolean notify(EventType eventType, Supplier<T> supplier);
}
