package cn.c2p.mes.module.backend.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import jakarta.annotation.Resource;

/**
 * API环境配置管理器
 *
 * 这个配置器的作用就像是一个智能的地址翻译器：
 * - 能够识别当前运行在哪个环境
 * - 自动选择正确的URL前缀和路径规则
 * - 确保签名计算使用正确的URI路径
 *
 * 设计理念：让同一套代码能够在不同环境下自动适配，
 * 就像同一个应用能够在不同操作系统上正常运行一样。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app.api")
public class ApiEnvironmentConfig {

    @Resource
    private Environment environment;

    // 内部访问配置（用于服务间调用和测试）
    private String internalHost = "127.0.0.1";
    private String internalPort = "38084";
    private String internalSchema = "http";

    // 外部访问配置（用于真实的客户端调用）
    private String externalHost;
    private String externalSchema = "https";

    // 路径前缀配置（关键配置）
    private String pathPrefix = "";  // 默认无前缀（开发环境）

    /**
     * 获取用于签名计算的API路径前缀
     *
     * 这个方法是解决多环境兼容问题的核心。它会根据当前环境
     * 自动返回正确的路径前缀，确保签名计算的准确性。
     *
     * @return 当前环境应该使用的路径前缀
     */
    public String getSignaturePathPrefix() {
        // 方案一：基于Spring Profile自动检测
        String[] activeProfiles = environment.getActiveProfiles();

        for (String profile : activeProfiles) {
            switch (profile.toLowerCase()) {
                case "dev":
                case "development":
                case "local":
                    return "";  // 开发环境无前缀
                case "test":
                case "testing":
                case "stage":
                case "staging":
                    return "/apis";  // 测试环境有nginx前缀
                case "prod":
                case "production":
                    return "/apis";  // 生产环境通常也有网关前缀
                default:
                    break;
            }
        }

        // 方案二：基于配置文件的显式配置
        return pathPrefix;
    }

    /**
     * 获取内部调用的完整基础URL
     *
     * @return 如：http://127.0.0.1:48080
     */
    public String getInternalBaseUrl() {
        return String.format("%s://%s:%s", internalSchema, internalHost, internalPort);
    }

    /**
     * 获取外部调用的完整基础URL
     *
     * @return 如：https://newqmbf.qmdzsw.cn
     */
    public String getExternalBaseUrl() {
        if (externalHost == null || externalHost.trim().isEmpty()) {
            // 如果未配置外部地址，使用内部地址
            return getInternalBaseUrl();
        }
        return String.format("%s://%s", externalSchema, externalHost);
    }

    /**
     * 构建用于签名的完整URI路径
     *
     * 这个方法是核心功能，它会自动添加环境相关的路径前缀
     *
     * @param apiPath 业务API路径，如：/admin-api/api/v1/client-bank-water-bill/create
     * @return 用于签名计算的完整URI路径
     */
    public String buildSignatureUri(String apiPath) {
        String prefix = getSignaturePathPrefix();

        // 确保路径格式正确
        String cleanPrefix = prefix.endsWith("/") ? prefix.substring(0, prefix.length() - 1) : prefix;
        String cleanApiPath = apiPath.startsWith("/") ? apiPath : "/" + apiPath;

        return cleanPrefix + cleanApiPath;
    }

    /**
     * 构建用于HTTP调用的完整URL
     *
     * @param apiPath 业务API路径
     * @param useInternal 是否使用内部地址
     * @return 完整的HTTP请求URL
     */
    public String buildHttpUrl(String apiPath, boolean useInternal) {
        String baseUrl = useInternal ? getInternalBaseUrl() : getExternalBaseUrl();
        String fullPath = buildSignatureUri(apiPath);

        return baseUrl + fullPath;
    }
}