package com.eduhub.trade.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class XxlJobConfig {

    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${xxl.job.executor.port}")
    private int port;

    @Value("${xxl.job.accessToken}")
    private String accessToken;

    //注册执行器，用于处理任务
    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(adminAddresses); // 设置 XxlJob 服务器地址
        executor.setAppname(appname); // 设置 XxlJob 执行器名称
        executor.setPort(port); // 设置 XxlJob 执行器端口
        executor.setAccessToken(accessToken); // 设置 XxlJob 访问令牌
        executor.setAddress("http://127.0.0.1:" + port); // 显式指定注册地址，防止自动探测到 APIPA 地址
        executor.setLogPath("D:/data/applogs/xxl-job/jobhandler"); // 设置 XxlJob 日志路径
        executor.setLogRetentionDays(30); // 设置 XxlJob 日志保留天数
        return executor;
    }
}
