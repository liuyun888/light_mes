package cn.c2p.mes.module.backend.insurance.bank;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 远程银行流水服务
 */
@Slf4j
@Service
public class RemoteBankBillService {

    @Value("${remote-api.bank-water.base-url}")
    private String baseUrl;

    @Value("${remote-api.bank-water.client-id}")
    private String clientId;

    @Value("${remote-api.bank-water.api-secret}")
    private String apiSecret;

    @Resource
    private BankApiSignatureUtil signatureUtil;

    /**
     * 调用保服创建银行流水接口，返回请求/响应信息供记录 API 日志
     */
    public CreateBankBillResult createBankBill(Map<String, Object> billData) {
        String uri = "/admin-api/api/v1/client-bank-water-bill/create";
        String url = baseUrl + uri;
        String body = JSONUtil.toJsonStr(billData);

        // 生成签名 - 从完整 URL 中提取 URI 路径部分，确保与保服端 request.getRequestURI() 一致
        String signatureUri = extractUriFromUrl(url);
        log.debug("【签名URI提取】完整URL: {}, 提取的URI: {}", url, signatureUri);
        Map<String, String> headers = signatureUtil.generateHeaders("POST", signatureUri, null, body, clientId, apiSecret);

        // 发送请求
        try (HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .header("tenant-id", "1")
                .body(body)
                .timeout(5000)
                .execute()) {

            String result = response.body();
            log.info("调用银行接口结果: code={}, body={}", response.getStatus(), result);

            if (!response.isOk()) {
                throw new RuntimeException("API调用失败: " + result);
            }

            if (!result.contains("\"code\":0") && !result.contains("\"code\": 0")) {
                throw new RuntimeException("API业务返回失败: " + result);
            }

            String requestHeadersStr = JSONUtil.toJsonStr(headers);
            return new CreateBankBillResult(url, requestHeadersStr, body, result);
        }
    }

    /**
     * 主动查询远程支付状态
     * @param businessNo 业务单号
     * @return 远程状态对象 (包含 statusDesc, failReason 等)
     */
    public JSONObject queryRemotePaymentStatus(String businessNo) {
        // 1. 拼接 URL
        String uri = "/admin-api/api/v1/client-bank-water-bill/status/" + businessNo;
        String url = baseUrl + uri;

        // 2. 生成签名
        // 重点：保服端使用 request.getRequestURI() 获取 URI
        // 需要确保签名时使用的 URI 与保服端获取的 URI 完全一致
        // 从完整 URL 中提取 URI 路径部分（去掉协议和域名）
        String signatureUri = extractUriFromUrl(url);
        log.debug("【签名URI提取】完整URL: {}, 提取的URI: {}", url, signatureUri);
        Map<String, String> headers = signatureUtil.generateHeaders("GET", signatureUri, null, null, clientId, apiSecret);

        // 3. 发送请求
        try (HttpResponse response = HttpRequest.get(url)
                .addHeaders(headers)
                .header("tenant-id", "1") // 必填：默认租户
                .timeout(5000)
                .execute()) {

            String result = response.body();
            log.info("查询流水状态结果 - 单号: {}, 响应: {}", businessNo, result);

            if (!response.isOk()) {
                log.error("查询请求失败: {}", result);
                return null;
            }

            // 4. 解析结果
            JSONObject json = JSONUtil.parseObj(result);
            if (json.getInt("code") == 0) {
                // 返回 data 部分
                return json.getJSONObject("data");
            } else {
                log.warn("业务查询失败: {}", json.getStr("msg"));
                return null;
            }
        } catch (Exception e) {
            log.error("查询远程接口异常", e);
            return null;
        }
    }

    /**
     * 从完整 URL 中提取 URI 路径部分
     * 例如：https://newqmbf.qmdzsw.cn/apis/admin-api/xxx -> /apis/admin-api/xxx
     * 这样可以确保与保服端 request.getRequestURI() 获取的 URI 一致
     */
    private String extractUriFromUrl(String url) {
        try {
            // 使用 java.net.URL 解析 URL
            java.net.URL urlObj = new java.net.URL(url);
            String path = urlObj.getPath();
            // 如果 path 为空，返回 "/"
            return path.isEmpty() ? "/" : path;
        } catch (Exception e) {
            log.error("从URL提取URI失败: {}", url, e);
            // 如果解析失败，尝试手动提取
            int index = url.indexOf("://");
            if (index > 0) {
                String afterProtocol = url.substring(index + 3);
                int pathIndex = afterProtocol.indexOf("/");
                if (pathIndex >= 0) {
                    return afterProtocol.substring(pathIndex);
                }
            }
            // 如果都失败了，返回原始 URI（向后兼容）
            return url.startsWith("/") ? url : "/" + url;
        }
    }
}