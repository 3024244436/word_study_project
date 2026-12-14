package com.vocab.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.vocab.mapper")
public class MybatisPlusConfig {
}
