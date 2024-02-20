package com.easyflow.engine.handler;

import java.util.List;

public interface FlowNoticeProvider {
    void notice(List<String> userId,String instanceId);

}
