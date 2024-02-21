package com.easyflow.engine.impl;


import com.easyflow.engine.entity.FlowTaskTb;
import com.easyflow.engine.enums.EventType;
import com.easyflow.engine.listener.TaskListener;

import java.util.function.Supplier;

/**
 * 同步监听任务事件，需要注入该监听器有效
 * </p>
 */
public class DefaultTaskListener implements TaskListener {

    @Override
    public boolean notify(EventType eventType, Supplier<FlowTaskTb> supplier) {
        System.out.println("当前执行任务 = " + supplier.get().getTaskName() +
                " ，执行事件 = " + eventType.name());
        return true;
    }

}
