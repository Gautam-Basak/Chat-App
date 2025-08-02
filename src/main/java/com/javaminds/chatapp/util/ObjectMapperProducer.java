package com.javaminds.chatapp.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ObjectMapperProducer {

    @Bean
    public ObjectMapper produceObjectMapper() {
        return ObjectMapperFactory.get();
    }
}
