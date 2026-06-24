package com.pfm.transactionservice.config;

import com.pfm.pfmcommon.context.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignUserContextInterceptor {

    @Bean
    public RequestInterceptor userContextRequestInterceptor() {
        return (RequestTemplate template) -> {
            Long userId = UserContext.getUserId();
            if (userId != null) {
                template.header("X-User-Id", userId.toString());
            }
        };
    }
}
