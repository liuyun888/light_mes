package cn.c2p.mes.module.infra.framework.web.config;

import cn.c2p.mes.framework.swagger.config.MesSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * infra 模块的 web 组件的 Configuration
 *
 * @author lyk
 */
@Configuration(proxyBeanMethods = false)
public class InfraWebConfiguration {

    /**
     * infra 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi infraGroupedOpenApi() {
        return MesSwaggerAutoConfiguration.buildGroupedOpenApi("infra");
    }

}
