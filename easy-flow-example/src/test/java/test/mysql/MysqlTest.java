/*
 * Copyright 2023-2025 Licensed under the AGPL License
 */
package test.mysql;


import com.easyflow.engine.core.FlowActor;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import test.TestFlowLong;

/**
 * Mysql 测试基类
 */
@RunWith(SpringRunner.class)
@ActiveProfiles("dev")
@TestPropertySource({"classpath:application-dev.yml"})
@SpringBootTest
public class MysqlTest extends TestFlowLong {
    protected FlowActor testCreator = FlowActor.of(null,"1", "测试001");
    protected FlowActor test2Creator = FlowActor.of(null,"2", "测试002");
    protected FlowActor test3Creator = FlowActor.of(null,"3", "测试003");
}
