package org.example.wechat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupLogger implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);


    @Value("${service.instance.channel}")
    private String serviceInstanceChannel;

    @Value("${spring.data.redis.host}")
    private String redisHost;

    @Value("${spring.data.redis.port}")
    private String redisPort;

    @Override
    public void run(ApplicationArguments args) {
        log.info("🚀 Application Started");
        log.info("📡 SERVICE_INSTANCE_CHANNEL: {}", serviceInstanceChannel);
        log.info("🔌 Redis Host: {}", redisHost);
        log.info("🔌 Redis Port: {}", redisPort);
    }
}
