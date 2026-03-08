package cn.c2p.mes.module.backend.common.config;

import cn.c2p.mes.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * Backend 模块安全配置：小程序会员接口使用 Redis member_token，需放行由 Controller 自行校验
 */
@Configuration
public class BackendSecurityConfiguration {

    @Bean("backendAuthorizeRequestsCustomizer")
    public AuthorizeRequestsCustomizer authorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {
            @Override
            public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
                // 小程序端 /app-api/member/** 使用 member_token（Redis），不走 OAuth2，由 Controller 校验
                registry.requestMatchers(buildAppApi("/member/**")).permitAll();
            }
        };
    }
}
