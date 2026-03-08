package cn.c2p.mes.module.backend.common.config;

import cn.c2p.mes.module.backend.common.util.HttpClientUtil;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP客户端配置类
 *
 * 这个配置类解决了RestTemplate Bean冲突的问题。
 * 通过@Primary注解，我们告诉Spring：当有多个RestTemplate Bean时，
 * 优先选择这个Bean。这就像在两个同名员工中指定一个为"默认联系人"。
 */
@Configuration
@ConfigurationProperties(prefix = "app.http-client")
public class HttpClientConfig {

    private int connectTimeout = 10000;
    private int readTimeout = 30000;

    /**
     * 创建后端通用的RestTemplate Bean
     *
     * 重要改进：使用更具体的Bean名称，避免与银行直连模块的Bean冲突。
     * 这就像给两个张工程师分别取"后端张工程师"和"银行张工程师"的称呼，
     * 这样就不会再有歧义了。
     */
    @Bean("backendHttpClientRestTemplate")  // 使用更具体的名称
    @Primary
    public RestTemplate backendHttpClientRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }

    // 同时，如果HttpClientUtil也被注册为Bean，也要重命名
    @Bean("backendHttpClientUtil")  // 避免与BCM模块的httpClientUtil冲突
    public HttpClientUtil backendHttpClientUtil() {
        return new HttpClientUtil(connectTimeout, readTimeout);
    }

    // getter和setter方法保持不变
    public int getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(int readTimeout) {
        this.readTimeout = readTimeout;
    }
}