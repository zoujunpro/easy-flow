package com.easyflow.engine;

import com.easyflow.engine.core.FlowActor;
import com.easyflow.engine.entity.FlowProcessTb;
import com.easyflow.engine.util.StreamUtils;

import java.io.InputStream;

public interface ProcessService {



    /**
     * 根据主键ID获取流程定义对象
     *
     * @param id 流程定义id
     * @return Process 流程定义对象
     */
    FlowProcessTb getProcessById(Long id);

    /**
     * 根据流程名称或版本号查找流程定义对象
     *
     * @param processKey 流程定义key
     * @param version    版本号
     * @return {@link FlowProcessTb}
     */
    FlowProcessTb getProcessByVersion(String processKey, Integer version);

    default FlowProcessTb getProcessByKey(String processKey) {
        return getProcessByVersion(processKey, null);
    }



    /**
     * 根据本地 resource 资源名称部署流程
     *
     * @param resourceName 资源名称
     * @param flowActor  流程任务部署者
     * @param repeat       是否重复部署 true 存在版本+1新增一条记录 false 存在流程直接返回
     * @return 流程定义ID
     */
    default Long deployByResource(String resourceName, FlowActor flowActor, boolean repeat) {
        return this.deploy(StreamUtils.getResourceAsStream(resourceName), flowActor, repeat);
    }

    /**
     * 根据InputStream输入流，部署流程定义
     *
     * @param input       流程定义输入流
     * @param flowActor 流程任务部署者
     * @param repeat      是否重复部署 true 存在版本+1新增一条记录 false 存在流程直接返回
     * @return 流程定义ID
     */
    default Long deploy(InputStream input, FlowActor flowActor, boolean repeat) {
        return StreamUtils.readBytes(input, t -> this.deploy(t, flowActor, repeat));
    }

    /**
     * 根据 流程定义jsonString 部署流程定义
     *
     * @param jsonString  流程定义json字符串
     * @param flowActor 流程任务部署者
     * @param repeat      是否重复部署 true 存在版本+1新增一条记录 false 存在流程直接返回
     * @return 流程定义ID
     */
    Long deploy(String jsonString, FlowActor flowActor, boolean repeat);

    /**
     * 卸载指定的定义流程，更新为未启用状态
     *
     * @param id 流程定义ID
     * @return true 成功 false 失败
     */
    boolean undeploy(Long id);


}
