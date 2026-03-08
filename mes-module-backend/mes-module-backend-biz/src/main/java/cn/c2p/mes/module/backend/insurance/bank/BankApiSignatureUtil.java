package cn.c2p.mes.module.backend.insurance.bank;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 银行接口签名工具
 */
@Slf4j
@Component
public class BankApiSignatureUtil {

    public Map<String, String> generateHeaders(String method, String uri, String queryString, String body,
                                               String clientId, String apiSecret) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = IdUtil.fastSimpleUUID();

        // 使用 TreeMap 确保参数按字典序排序
        TreeMap<String, String> params = new TreeMap<>();
        params.put("method", method.toUpperCase());
        params.put("uri", uri);
        params.put("timestamp", timestamp);
        params.put("nonce", nonce);

        if (StrUtil.isNotBlank(queryString)) {
            params.put("query", queryString);
        }
        if (StrUtil.isNotBlank(body)) {
            params.put("body", body);
        }

        // 拼接签名字符串
        StringBuilder signString = new StringBuilder();
        for (String key : params.keySet()) {
            signString.append(key).append("=").append(params.get(key)).append("&");
        }
        if (signString.length() > 0) {
            signString.setLength(signString.length() - 1);
        }

        // 计算 HMAC-SHA256
        // 注意：按照文档，使用 apiSecret 作为密钥，signString 作为待签名数据
        // 确保与保服端 SignatureUtil.hmacSha256Hex 方法完全一致
        // 保服端使用：key.getBytes("UTF-8") 和 hmac.digestHex(data)，其中 data 是 String
        HMac hMac = new HMac(HmacAlgorithm.HmacSHA256, apiSecret.getBytes(StandardCharsets.UTF_8));
        // 使用与保服端完全相同的方式：digestHex(String)
        String signature = hMac.digestHex(signString.toString());

        // 添加详细的调试日志，方便排查签名问题
        // 注意：apiSecret 的前几位和后几位用于验证配置是否正确，不输出完整密钥
        String apiSecretMask = apiSecret != null && apiSecret.length() > 10 
                ? apiSecret.substring(0, 6) + "..." + apiSecret.substring(apiSecret.length() - 6)
                : "null";
        log.warn("【签名计算详情】方法: {}, URI: {}, 待签名字符串: {}, apiSecret(掩码): {}, 签名结果: {}", 
                method, uri, signString.toString(), apiSecretMask, signature);

        Map<String, String> headers = new HashMap<>();
        headers.put("X-Client-Id", clientId);
        headers.put("X-Timestamp", timestamp);
        headers.put("X-Nonce", nonce);
        headers.put("X-Signature", signature);
        return headers;
    }
}