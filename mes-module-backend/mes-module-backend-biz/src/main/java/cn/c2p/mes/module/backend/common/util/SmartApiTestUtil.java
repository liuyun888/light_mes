package cn.c2p.mes.module.backend.common.util;

import cn.c2p.mes.module.backend.common.config.ApiEnvironmentConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import jakarta.annotation.Resource;

/**
 * 真实环境测试版的智能API测试工具
 *
 * 这个最终版本专注于测试的真实性和可靠性：
 * 1. 所有调用都使用外部域名，确保测试的真实性
 * 2. 内部调用和curl命令使用完全相同的签名参数
 * 3. 环境感知的路径前缀处理
 * 4. 与服务端完全一致的签名算法
 * 5. 精简的接口设计，专注于核心功能
 *
 * 设计理念：让测试接口经历与真实客户端完全相同的网络环境，
 * 这样可以验证完整的调用链路，包括DNS解析、负载均衡、
 * nginx代理、SSL证书等所有外部访问相关的配置。
 */
@Slf4j
@Component
public class SmartApiTestUtil {

    @Resource
    private ApiEnvironmentConfig apiConfig;

    /**
     * 生成统一的测试请求参数
     *
     * 这个方法是核心方法，它生成一套统一的签名参数，
     * 这些参数将被HTTP调用和curl命令共同使用，确保完全一致。
     *
     * @param method HTTP方法（GET、POST等）
     * @param apiPath API路径（如：/admin-api/api/v1/client-bank-water-bill/create）
     * @param queryParams 查询参数字符串（如：pageNo=1&pageSize=10）
     * @param requestBody 请求体内容（POST请求使用）
     * @param apiSecret API密钥
     * @return 统一的测试请求参数对象
     */
    public UnifiedTestParams generateUnifiedParams(String method, String apiPath,
                                                   String queryParams, String requestBody,
                                                   String apiSecret) {

        // 生成统一的时间戳和随机数
        // 这些参数将被HTTP调用和curl命令共同使用
        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = "test_nonce2_" + timestamp + "_" + (int)(Math.random() * 1000);

        // 构建用于签名的URI（包含环境相关的路径前缀）
        String signatureUri = buildSignatureUri(apiPath);

        // 构建外部访问的完整URL
        String externalUrl = buildExternalUrl(apiPath);

        // 计算签名（使用与服务端完全一致的算法）
        String signature = calculateSignature(
                method, signatureUri, queryParams, requestBody, timestamp, nonce, apiSecret
        );

        return UnifiedTestParams.builder()
                .method(method)
                .externalUrl(externalUrl)
                .signatureUri(signatureUri)
                .queryParams(queryParams)
                .requestBody(requestBody)
                .timestamp(timestamp)
                .nonce(nonce)
                .signature(signature)
                .build();
    }

    /**
     * 计算API签名（与服务端完全一致的算法）
     *
     * 这个方法严格按照ApiSecurityInterceptor的逻辑来计算签名，
     * 确保客户端和服务端使用完全相同的算法和参数顺序。
     *
     * 关键要点：
     * - 使用TreeMap确保参数按字典序排序
     * - 根据HTTP方法正确处理body和query参数
     * - 使用SignatureUtil.hmacSha256Hex与服务端保持一致
     */
    public String calculateSignature(String method, String uri, String queryParams,
                                     String requestBody, String timestamp, String nonce,
                                     String apiSecret) {
        try {
            // 使用TreeMap确保参数按字典序排序（与ApiSecurityInterceptor一致）
            java.util.TreeMap<String, String> params = new java.util.TreeMap<>();

            // 添加基本参数（所有请求都需要）
            params.put("method", method.toUpperCase());
            params.put("uri", uri);
            params.put("timestamp", timestamp);
            params.put("nonce", nonce);

            // 处理查询参数（GET请求通常有，POST请求通常没有）
            if (queryParams != null && !queryParams.trim().isEmpty()) {
                params.put("query", queryParams);
            }

            // 处理请求体（POST请求通常有，GET请求不应该有）
            if (requestBody != null && !requestBody.trim().isEmpty()) {
                params.put("body", requestBody);
            }

            // 构建待签名字符串
            StringBuilder signString = new StringBuilder();
            for (String key : params.keySet()) {
                signString.append(key).append("=").append(params.get(key)).append("&");
            }

            // 移除最后的 & 符号
            if (signString.length() > 0) {
                signString.setLength(signString.length() - 1);
            }

            // 关键：使用与服务端完全相同的签名工具类
            String signature = SignatureUtil.hmacSha256Hex(apiSecret, signString.toString());

            log.warn("签名计算 - 方法: {}, URI: {}, 待签名字符串: {}, 结果: {}",
                    method, uri, signString.toString(), signature);

            return signature;

        } catch (Exception e) {
            log.error("签名计算失败", e);
            throw new RuntimeException("签名计算失败: " + e.getMessage());
        }
    }

    /**
     * 构建外部访问的完整URL
     *
     * 这是现在唯一的URL构建方法，确保所有调用都使用外部域名，
     * 验证真实的网络环境和配置。
     */
    public String buildExternalUrl(String apiPath) {
        return apiConfig.buildHttpUrl(apiPath, false);  // false表示使用外部地址
    }

    /**
     * 构建用于签名计算的URI路径
     *
     * 这个方法会根据当前环境自动添加正确的路径前缀：
     * - 开发环境：无前缀，如 /admin-api/api/v1/...
     * - 测试环境：有前缀，如 /apis/admin-api/api/v1/...
     */
    public String buildSignatureUri(String apiPath) {
        return apiConfig.buildSignatureUri(apiPath);
    }

    /**
     * 获取外部访问的基础URL
     *
     * 返回配置的外部域名，如：https://newqmbf.qmdzsw.cn
     */
    public String getExternalBaseUrl() {
        return apiConfig.getExternalBaseUrl();
    }

    /**
     * 获取当前运行环境的描述
     *
     * 这个方法帮助开发者了解当前的环境配置，便于调试。
     */
    public String getCurrentEnvironmentDescription() {
        String prefix = apiConfig.getSignaturePathPrefix();
        String baseUrl = getExternalBaseUrl();

        if (prefix == null || prefix.isEmpty()) {
            return String.format("开发环境（无路径前缀）- %s", baseUrl);
        } else if ("/apis".equals(prefix)) {
            return String.format("测试/生产环境（nginx代理，路径前缀：/apis）- %s", baseUrl);
        } else {
            return String.format("自定义环境（路径前缀：%s）- %s", prefix, baseUrl);
        }
    }

    /**
     * 验证当前配置（用于调试）
     *
     * 这个方法帮助开发者验证环境配置是否正确加载。
     */
    public void logCurrentConfiguration() {
        log.info("=== SmartApiTestUtil 配置验证 ===");
        log.info("路径前缀: '{}'", apiConfig.getSignaturePathPrefix());
        log.info("外部基础URL: {}", getExternalBaseUrl());
        log.info("当前环境: {}", getCurrentEnvironmentDescription());
        log.info("================================");
    }

    /**
     * 统一测试参数对象
     *
     * 这个对象包含了执行HTTP调用和生成curl命令所需的所有参数，
     * 确保两者使用完全相同的数据。
     */
    @lombok.Data
    @lombok.Builder
    public static class UnifiedTestParams {
        private String method;           // HTTP方法
        private String externalUrl;     // 外部访问的完整URL
        private String signatureUri;    // 用于签名计算的URI路径
        private String queryParams;     // 查询参数字符串
        private String requestBody;     // 请求体内容
        private String timestamp;       // 时间戳
        private String nonce;           // 随机数
        private String signature;       // 计算好的签名
    }

    // 保留向后兼容的方法，但内部使用新的统一参数生成
    @Deprecated
    public ApiTestRequest buildTestRequest(String method, String apiPath,
                                           String queryParams, String requestBody,
                                           String apiSecret) {
        UnifiedTestParams params = generateUnifiedParams(method, apiPath, queryParams, requestBody, apiSecret);

        return ApiTestRequest.builder()
                .method(params.getMethod())
                .httpUrl(params.getExternalUrl())
                .signatureUri(params.getSignatureUri())
                .queryParams(params.getQueryParams())
                .timestamp(params.getTimestamp())
                .nonce(params.getNonce())
                .signature(params.getSignature())
                .requestBody(params.getRequestBody())
                .build();
    }

    // 保留旧的数据结构以确保向后兼容
    @lombok.Data
    @lombok.Builder
    public static class ApiTestRequest {
        private String method;           // HTTP方法
        private String httpUrl;          // 用于HTTP调用的完整URL
        private String signatureUri;     // 用于签名计算的URI路径
        private String queryParams;      // 查询参数字符串
        private String timestamp;        // 时间戳
        private String nonce;            // 随机数
        private String signature;        // 计算好的签名
        private String requestBody;      // 请求体内容
    }
}