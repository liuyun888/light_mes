package cn.c2p.mes.module.backend.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

/**
 * 优化版HTTP客户端调用工具
 *
 * 主要改进：
 * 1. 添加连接超时和读取超时配置
 * 2. 增强异常处理，特别是超时异常
 * 3. 提供可配置的超时参数
 */
@Slf4j
public class HttpClientUtil {

    private final RestTemplate restTemplate;

    // 默认超时配置（单位：毫秒）
    private static final int DEFAULT_CONNECT_TIMEOUT = 10000;  // 10秒连接超时
    private static final int DEFAULT_READ_TIMEOUT = 30000;     // 30秒读取超时

    /**
     * 使用默认超时配置的构造函数
     */
    public HttpClientUtil() {
        this(DEFAULT_CONNECT_TIMEOUT, DEFAULT_READ_TIMEOUT);
    }

    /**
     * 自定义超时配置的构造函数
     *
     * @param connectTimeout 连接超时时间（毫秒）
     * @param readTimeout 读取超时时间（毫秒）
     */
    public HttpClientUtil(int connectTimeout, int readTimeout) {
        // 创建并配置请求工厂
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);  // 连接超时
        factory.setReadTimeout(readTimeout);        // 读取超时

        // 使用配置好的工厂创建RestTemplate
        this.restTemplate = new RestTemplate(factory);

        log.info("HttpClientUtil初始化完成，连接超时: {}ms, 读取超时: {}ms",
                connectTimeout, readTimeout);
    }

    /**
     * 发送GET请求
     */
    public HttpCallResult sendGetRequest(String url, HttpHeaders headers) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("发送GET请求到: {}", url);

            HttpEntity<String> requestEntity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, requestEntity, String.class);

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("GET请求成功，状态码: {}, 执行时间: {}ms",
                    response.getStatusCode(), executionTime);

            return HttpCallResult.builder()
                    .success(true)
                    .statusCode(response.getStatusCode().value())
                    .responseBody(response.getBody())
                    .headers(response.getHeaders())
                    .executionTimeMs(executionTime)
                    .build();

        } catch (ResourceAccessException e) {
            // 专门处理超时和连接异常
            long executionTime = System.currentTimeMillis() - startTime;
            String errorMsg = "连接异常: " + e.getMessage();

            if (e.getMessage().contains("timeout") || e.getMessage().contains("timed out")) {
                errorMsg = "请求超时: " + e.getMessage();
                log.error("GET请求超时，URL: {}, 执行时间: {}ms", url, executionTime);
            } else {
                log.error("GET请求连接异常，URL: {}", url, e);
            }

            return HttpCallResult.builder()
                    .success(false)
                    .statusCode(0)
                    .errorMessage(errorMsg)
                    .executionTimeMs(executionTime)
                    .build();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("GET请求失败，状态码: {}, 执行时间: {}ms, 错误信息: {}",
                    e.getStatusCode(), executionTime, e.getResponseBodyAsString());

            return HttpCallResult.builder()
                    .success(false)
                    .statusCode(e.getStatusCode().value())
                    .responseBody(e.getResponseBodyAsString())
                    .errorMessage(e.getMessage())
                    .executionTimeMs(executionTime)
                    .build();

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("GET请求发生未知异常，执行时间: {}ms", executionTime, e);

            return HttpCallResult.builder()
                    .success(false)
                    .statusCode(0)
                    .errorMessage("请求异常: " + e.getMessage())
                    .executionTimeMs(executionTime)
                    .build();
        }
    }

    /**
     * 发送POST请求
     */
    public HttpCallResult sendPostRequest(String url, HttpHeaders headers, String requestBody) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("发送POST请求到: {}, 请求体长度: {}", url,
                    requestBody != null ? requestBody.length() : 0);

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, requestEntity, String.class);

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("POST请求成功，状态码: {}, 执行时间: {}ms",
                    response.getStatusCode(), executionTime);

            return HttpCallResult.builder()
                    .success(true)
                    .statusCode(response.getStatusCode().value())
                    .responseBody(response.getBody())
                    .headers(response.getHeaders())
                    .executionTimeMs(executionTime)
                    .build();

        } catch (ResourceAccessException e) {
            // 专门处理超时和连接异常
            long executionTime = System.currentTimeMillis() - startTime;
            String errorMsg = "连接异常: " + e.getMessage();

            if (e.getMessage().contains("timeout") || e.getMessage().contains("timed out")) {
                errorMsg = "请求超时: " + e.getMessage();
                log.error("POST请求超时，URL: {}, 执行时间: {}ms", url, executionTime);
            } else {
                log.error("POST请求连接异常，URL: {}", url, e);
            }

            return HttpCallResult.builder()
                    .success(false)
                    .statusCode(0)
                    .errorMessage(errorMsg)
                    .executionTimeMs(executionTime)
                    .build();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("POST请求失败，状态码: {}, 执行时间: {}ms, 错误信息: {}",
                    e.getStatusCode(), executionTime, e.getResponseBodyAsString());

            return HttpCallResult.builder()
                    .success(false)
                    .statusCode(e.getStatusCode().value())
                    .responseBody(e.getResponseBodyAsString())
                    .errorMessage(e.getMessage())
                    .executionTimeMs(executionTime)
                    .build();

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("POST请求发生未知异常，执行时间: {}ms", executionTime, e);

            return HttpCallResult.builder()
                    .success(false)
                    .statusCode(0)
                    .errorMessage("请求异常: " + e.getMessage())
                    .executionTimeMs(executionTime)
                    .build();
        }
    }

    /**
     * HTTP调用结果封装类
     */
    @lombok.Data
    @lombok.Builder
    public static class HttpCallResult {
        private boolean success;           // 是否成功
        private int statusCode;           // HTTP状态码
        private String responseBody;      // 响应内容
        private HttpHeaders headers;      // 响应头
        private String errorMessage;     // 错误信息
        private long executionTimeMs;    // 执行时间（毫秒）
    }
}