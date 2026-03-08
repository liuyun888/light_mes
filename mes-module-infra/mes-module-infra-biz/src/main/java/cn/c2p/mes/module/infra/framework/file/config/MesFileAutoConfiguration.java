package cn.c2p.mes.module.infra.framework.file.config;

import cn.c2p.mes.module.infra.framework.file.core.client.FileClientFactory;
import cn.c2p.mes.module.infra.framework.file.core.client.FileClientFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件配置类
 *
 * @author lyk
 */
@Configuration(proxyBeanMethods = false)
public class MesFileAutoConfiguration {

    @Bean
    public FileClientFactory fileClientFactory() {
        return new FileClientFactoryImpl();
    }

}
