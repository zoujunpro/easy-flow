package com.easyflow;

import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.FlowActor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class TestController {
    @Resource
    private FlowEngineService flowEngineService;
    protected static FlowActor flowActor = FlowActor.of(null, "test001", "测试001");

    @Transactional
    @PostMapping("/deploy")
    public String deploy(String json) {
        flowEngineService.getProcessService().deployByResource("test.json", flowActor, false);
        return "成功";

    }
}
