package cn.nichenyang.websocketchat.Config;

import cn.nichenyang.websocketchat.Component.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static cn.nichenyang.websocketchat.WebSocketChatApplication.*;

@Configuration
public class WebConfigure implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //registry.addResourceHandler("/uploadFile/**").addResourceLocations("file:/home/comet/uploadFile/");
        registry.addResourceHandler("/uploadFile/**")
                .addResourceLocations("file:"+filePath);
        registry.addResourceHandler("/public/**")
                .addResourceLocations("file:"+PublicFilePath);
        registry.addResourceHandler("/private/**")
                .addResourceLocations("file:"+PrivateFilePath);
        registry.addResourceHandler("/user/**")
                .addResourceLocations("file:"+UserFilePath);
    }
    @Autowired
    private LoginInterceptor loginInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor).excludePathPatterns("/login/**","/public/**","/gallery/**","/comment/**","/article/**","/note/**","/exchange/**")
                .addPathPatterns("/**");
    }
}
