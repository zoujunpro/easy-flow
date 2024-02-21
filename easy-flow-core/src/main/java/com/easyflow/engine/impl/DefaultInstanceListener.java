package com.easyflow.engine.impl;

import com.easyflow.engine.entity.FlowHisInstanceTb;
import com.easyflow.engine.enums.EventType;
import com.easyflow.engine.listener.InstanceListener;

import java.util.function.Supplier;

public class DefaultInstanceListener implements InstanceListener {
    @Override
    public boolean notify(EventType eventType, Supplier<FlowHisInstanceTb> supplier) {
        System.out.println("当前执行流程 = " + supplier.get().getId() +
                " ，执行事件 = " + eventType.name());
        return true;
    }
}
