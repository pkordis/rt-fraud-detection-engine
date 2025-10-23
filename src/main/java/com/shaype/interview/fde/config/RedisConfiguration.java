package com.shaype.interview.fde.config;

import com.shaype.interview.fde.model.service.Transaction;
import com.shaype.interview.fde.properties.RedisProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfiguration {
    @Bean
    public RedisConnectionFactory redisConnectionFactory(final RedisProperties redisProperties) {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisProperties.getHost());
        config.setPort(redisProperties.getPort());
        config.setDatabase(redisProperties.getDatabaseIndex());
        return new LettuceConnectionFactory(config);
    }

    @Bean
    @Qualifier("redisTemplateForTransaction")
    public RedisTemplate<String, Transaction> redisTemplateForTransaction(
        final RedisConnectionFactory redisConnectionFactory
    ) {
        return domainCentricRedisTemplateFactory(redisConnectionFactory, Transaction.class);
    }

    <T> RedisTemplate<String, T> domainCentricRedisTemplateFactory(
        final RedisConnectionFactory redisConnectionFactory,
        final Class<T> domainType
    ) {
        final RedisTemplate<String, T> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new Jackson2JsonRedisSerializer<>(domainType));
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        return template;
    }
}

