package com.easyflow;


import com.easyflow.config.EasyFlowAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(EasyFlowAutoConfiguration.class)
public class SpringTestMain {
    public static void main(String[] args) {
        SpringApplication.run(SpringTestMain.class, args);
    }
}
