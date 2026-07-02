package com.wz.agent.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.wz.agent.mapper")
public class MyBatisPlusConfig {
}
