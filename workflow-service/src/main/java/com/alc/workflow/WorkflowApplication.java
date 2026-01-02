package com.alc.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
@SpringBootApplication
@EntityScan(basePackages = "com.alc.model")
public class WorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkflowApplication.class, args);
    }
}
