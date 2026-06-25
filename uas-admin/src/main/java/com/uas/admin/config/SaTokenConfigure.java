package com.uas.admin.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 权限配置
 * 使用路由拦截方式对 API 进行登录和角色校验
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 路由拦截器
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 登录认证：除白名单外的所有请求都需要登录
                    SaRouter.match("/**")
                            .notMatch("/auth/login", "/auth/bcrypt", "/hello",
                                    "/oauth/authorize", "/oauth/token", "/oauth/userinfo", "/favicon.ico")
                            .check(r -> StpUtil.checkLogin());

                    // 角色认证：管理端 API 需要 admin 角色
                    SaRouter.match("/api/**")
                            .check(r -> StpUtil.checkRole("admin"));

                    // 认证相关接口也需要登录
                    SaRouter.match("/auth/me", "/auth/logout")
                            .check(r -> StpUtil.checkLogin());
                }))
                .addPathPatterns("/**");
    }
}
