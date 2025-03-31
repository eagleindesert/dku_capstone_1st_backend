package com.apps.dku_capstone_1st.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

@Configuration
public class MongoConfig {

    @Bean
    public MongoMappingContext mongoMappingContext(MongoCustomConversions customConversions) {
        MongoMappingContext mappingContext = new MongoMappingContext();
        mappingContext.setFieldNamingStrategy(fieldName -> {
            // 카멜케이스를 스네이크케이스로 변환
            String result = fieldName.getName().replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
            return result;
        });
        mappingContext.setSimpleTypeHolder(customConversions.getSimpleTypeHolder());
        return mappingContext;
    }
}