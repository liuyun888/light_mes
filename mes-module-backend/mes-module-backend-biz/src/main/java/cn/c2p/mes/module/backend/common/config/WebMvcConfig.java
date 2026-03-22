package cn.c2p.mes.module.backend.common.config;

import cn.c2p.mes.module.backend.common.interceptor.ApiSecurityInterceptor;
import cn.c2p.mes.module.backend.common.interceptor.MesAppVirtualUserInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import jakarta.annotation.Resource;

/**
 * Web配置类 - 严格控制对外API访问
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private ApiSecurityInterceptor apiSecurityInterceptor;
    @Resource
    private MesAppVirtualUserInterceptor mesAppVirtualUserInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. 对ClientBankWaterBillController的接口进行API密钥验证
        registry.addInterceptor(apiSecurityInterceptor)
                .addPathPatterns("/apis/admin-api/api/v1/client-bank-water-bill/**") // 拦截客户端银行流水API
                .order(1); // 设置优先级
        registry.addInterceptor(apiSecurityInterceptor)
                .addPathPatterns("/admin-api/api/v1/client-bank-water-bill/**") // 拦截客户端银行流水API
                .order(2); // 设置优先级

        // 2. 如果有其他需要API密钥验证的对外接口，可以继续添加
        // registry.addInterceptor(apiSecurityInterceptor)
        //         .addPathPatterns("/api/v1/other-external-api/**")
        //         .order(2);

        registry.addInterceptor(mesAppVirtualUserInterceptor)
                .addPathPatterns("/app-api/mes/**")
                .order(5);

        // 注意：不要拦截以下路径
        // - /open/** (公开的API密钥申请接口)
        // - /admin-api/** (管理后台接口，由其他认证机制保护)
        // - /backend/** (后台管理接口，由权限系统保护)
    }
}
