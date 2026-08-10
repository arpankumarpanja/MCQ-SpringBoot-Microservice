package com.alphabitagama.common.config;

import com.alphabitagama.common.constant.HeaderConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignClientInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        template.header(HeaderConstants.INTERNAL_SECRET_HEADER, HeaderConstants.INTERNAL_SECRET_VALUE);
    }
}
