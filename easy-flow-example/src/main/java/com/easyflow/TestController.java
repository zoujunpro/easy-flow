package com.easyflow;

import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.FlowActor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
public class TestController {
    @Resource
    private FlowEngineService flowEngineService;
    protected static FlowActor flowActor = FlowActor.of(null, "test001", "测试001");

    @Transactional
    @PostMapping("/deploy")
    public String deploy() {
        flowEngineService.getProcessService().deployByResource("test.json", flowActor, false);
        return "成功";
    }

    @Transactional
    @GetMapping("/startInstanceByProcessId")
    public String startInstanceByProcessId() {
        Map<String, Object> args = new HashMap<>();
        args.put("day", 8);
        args.put("assignee", "test001");
        flowEngineService.startInstanceByProcessId(1752582406982823937L, flowActor, args);
        return "成功";
    }

    @Transactional
    @GetMapping("/executeTask")
    public String executeTask() {
        Map<String, Object> args = new HashMap<>();
        args.put("day", 8);
        args.put("assignee", "test001");
        flowEngineService.executeTask(1752582406982823937L, flowActor, args);
        return "成功";
    }
}
