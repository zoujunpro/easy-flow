package com.easyflow;

import com.easyflow.engine.FlowEngineService;
import com.easyflow.engine.core.FlowActor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
public class TestController {
    @Resource
    private FlowEngineService flowEngineService;
    protected static FlowActor flowActor = FlowActor.of(null, "2", "李四");

    @Transactional
    @PostMapping("/deploy")
    public String deploy() {
        flowEngineService.getProcessService().deployByResource("test.json", flowActor, false);
        return "成功";
    }

    @Transactional
    @GetMapping("/startInstanceByProcessId")
    public String startInstanceByProcessId(@RequestParam Long processId) {
        Map<String, Object> args = new HashMap<>();
        args.put("day", 8);
        args.put("assignee", "test001");
        flowEngineService.startInstanceByProcessId(processId, flowActor, args);
        return "成功";
    }

    @Transactional
    @GetMapping("/executeTask")
    public String executeTask(@RequestParam Long instanceId) {
        Map<String, Object> args = new HashMap<>();
        args.put("day", 8);
        args.put("assignee", "test001");
        flowEngineService.executeTask(instanceId, flowActor, args);
        return "成功";
    }

    @Transactional
    @GetMapping("/rejectTask")
    public String rejectTask(@RequestParam Long instanceId) {
        Map<String, Object> args = new HashMap<>();
        args.put("day", 8);
        args.put("assignee", "test001");
        flowEngineService.rejectTask(instanceId, flowActor, args);
        return "成功";
    }

    @GetMapping("/findPerActor")
    public String findPerActor(@RequestParam Long instanceId) {
        Map<String, Object> args = new HashMap<>();
        args.put("day", 8);
        args.put("assignee", "test001");
        flowEngineService.findPerActorFlowFromProcessModel(instanceId, args);
        return "成功";
    }
}
