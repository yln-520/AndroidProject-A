package com.finance.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.io.File

/**
 * Web配置类
 * 配置静态资源映射，使上传的图片可以通过URL访问
 */
@Configuration
class WebConfig : WebMvcConfigurer {
    
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        // 映射上传的图片目录到 /uploads/images/** URL
        val uploadDir = File("uploads/images")
        if (!uploadDir.exists()) {
            uploadDir.mkdirs()
        }
        
        registry.addResourceHandler("/uploads/images/**")
            .addResourceLocations("file:${uploadDir.absolutePath}/")
        
        super.addResourceHandlers(registry)
    }
}


