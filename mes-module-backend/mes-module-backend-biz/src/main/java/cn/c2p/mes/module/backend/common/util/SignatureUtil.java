package cn.c2p.mes.module.backend.common.util;

import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import lombok.extern.slf4j.Slf4j;

/**
 * 签名工具类
 *
 * 这个工具类专门用于处理API请求的签名计算，采用HMAC-SHA256算法
 * 确保请求的完整性和身份验证的安全性
 */
@Slf4j
public class SignatureUtil {

    /**
     * 使用HMAC-SHA256算法生成签名
     *
     * @param data 待签名的数据
     * @param key 签名密钥
     * @return 十六进制格式的签名字符串
     */
    public static String hmacSha256Hex(String key, String data) {
        try {
            // 创建HMAC实例，使用SHA256算法
            HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, key.getBytes("UTF-8"));

            // 计算签名并返回十六进制字符串
            return hmac.digestHex(data);

        } catch (Exception e) {
            log.error("HMAC-SHA256签名计算失败", e);
            throw new RuntimeException("签名计算失败", e);
        }
    }

    /**
     * 验证签名是否正确
     *
     * @param data 原始数据
     * @param key 签名密钥
     * @param expectedSignature 期望的签名值
     * @return 验证结果
     */
    public static boolean verifySignature(String key, String data, String expectedSignature) {
        try {
            String calculatedSignature = hmacSha256Hex(key, data);
            return calculatedSignature.equals(expectedSignature);
        } catch (Exception e) {
            log.error("签名验证失败", e);
            return false;
        }
    }
}