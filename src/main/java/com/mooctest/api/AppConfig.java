package com.mooctest.api;

import com.mooctest.domain.service.TddTrainingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public TddTrainingService tddTrainingService() {
        return new TddTrainingService();
    }
}
