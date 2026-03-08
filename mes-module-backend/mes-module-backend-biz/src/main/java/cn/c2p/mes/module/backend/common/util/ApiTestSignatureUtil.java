package cn.c2p.mes.module.backend.common.util;

import lombok.extern.slf4j.Slf4j;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.TreeMap;

/**
 * API接口测试签名计算工具
 *
 * 这个工具类的作用就像是一个专业的"签名机器"：
 * - 输入：请求的各种参数和密钥
 * - 处理：按照规定的算法计算签名
 * - 输出：可以通过验证的签名字符串
 */
@Slf4j
public class ApiTestSignatureUtil {

    /**
     * 计算API请求签名
     *
     * 这个方法就像是一个精密的印章制作过程：
     * 1. 收集所有需要签名的信息（参数）
     * 2. 按照标准格式排列（字母顺序）
     * 3. 使用专用的印泥（HMAC-SHA256算法）
     * 4. 生成独特的印章（签名）
     *
     * @param method HTTP方法
     * @param uri 请求路径
     * @param queryString 查询参数字符串
     * @param requestBody 请求体内容
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @param apiSecret API密钥密文
     * @return 计算得到的签名
     */
    public static String calculateSignature(String method, String uri, String queryString,
                                            String requestBody, String timestamp, String nonce,
                                            String apiSecret) {
        try {
            // 创建有序的参数映射，确保签名的一致性
            // 就像整理文件时要按照字母顺序排列，确保每次都是相同的顺序
            TreeMap<String, String> params = new TreeMap<>();

            // 添加基本参数
            params.put("method", method);
            params.put("uri", uri);
            params.put("timestamp", timestamp);
            params.put("nonce", nonce);

            // 如果有查询参数，添加进去
            if (queryString != null && !queryString.trim().isEmpty()) {
                params.put("query", queryString);
            }

            // 如果有请求体，添加进去
            if (requestBody != null && !requestBody.trim().isEmpty()) {
                params.put("body", requestBody);
            }

            // 构建待签名字符串，就像把所有信息按顺序写成一行
            StringBuilder signString = new StringBuilder();
            for (String key : params.keySet()) {
                signString.append(key).append("=").append(params.get(key)).append("&");
            }

            // 移除最后的 & 符号
            if (signString.length() > 0) {
                signString.setLength(signString.length() - 1);
            }

            // 使用HMAC-SHA256算法计算签名
            // 这就像是用特殊的印泥和印章在文件上盖章
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(apiSecret.getBytes(), "HmacSHA256");
            mac.init(secretKey);

            byte[] hash = mac.doFinal(signString.toString().getBytes());

            // 将字节数组转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            String signature = hexString.toString();

            // 记录签名计算过程，便于调试
            log.debug("签名计算详情 - 待签名字符串: {}, 计算结果: {}", signString.toString(), signature);

            return signature;

        } catch (Exception e) {
            log.error("签名计算失败", e);
            throw new RuntimeException("签名计算失败: " + e.getMessage());
        }
    }

    /**
     * 生成当前时间戳（毫秒）
     * 这就像是自动获取当前的准确时间
     */
    public static String getCurrentTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * 生成随机数
     * 这就像是生成一个独特的序列号，确保每次请求都不重复
     */
    public static String generateNonce(String prefix) {
        return prefix + "_nonce_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
}