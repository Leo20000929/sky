package com.sky.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * redisTemplate配置类，可不写
 */
@Slf4j
@Configuration
public class RedisConfiguration {

    @Bean
    public RedisTemplate redisTemplate(RedisConnectionFactory connectionFactory) {
        log.info("初始化RedisTemplate。。。。");
        //设置key的序列化器StringRedisSerializer，默认是JdkSerializationRedisSerializer
        RedisTemplate redisTemplate = new RedisTemplate();
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        //不推荐添加value的序列化器
//        redisTemplate.setValueSerializer(new StringRedisSerializer());
        //通过redis的连接工厂来创建RedisTemplate对象
        redisTemplate.setConnectionFactory(connectionFactory);
        return redisTemplate;
    }
}
