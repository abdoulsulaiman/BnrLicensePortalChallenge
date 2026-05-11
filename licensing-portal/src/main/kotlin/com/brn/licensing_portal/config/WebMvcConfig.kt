package com.brn.licensing_portal.config

import com.brn.licensing_portal.interceptors.RequestLoggingInterceptor
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebMvcConfig (
    private val requestLoggingInterceptor : RequestLoggingInterceptor
) :WebMvcConfigurer{

    override fun addInterceptors(registry: org.springframework.web.servlet.config.annotation.InterceptorRegistry) {
        registry.addInterceptor(requestLoggingInterceptor)
    }

}