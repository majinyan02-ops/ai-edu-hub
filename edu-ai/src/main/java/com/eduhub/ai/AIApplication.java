package com.eduhub.ai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication  //复合注解，等价于 @Configuration + @EnableAutoConfiguration + @ComponentScan，标识这是 Spring Boot 启动类，自动扫描当前包及子包的 Bean
@MapperScan("com.eduhub.ai.mapper")  // 扫描 MyBatis 映射接口，自动创建实现类
@EnableDiscoveryClient  //向 Nacos 注册中心注册服务，让其他服务能发现 edu-ai
@EnableFeignClients(basePackages = "com.eduhub.api.client")
public class AIApplication {

    public static void main(String[] args) {
        SpringApplication.run(AIApplication.class, args);
    }
}
