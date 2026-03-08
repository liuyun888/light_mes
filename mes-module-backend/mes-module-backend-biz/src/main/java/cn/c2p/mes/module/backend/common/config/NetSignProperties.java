package cn.c2p.mes.module.backend.common.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;

/**
 * 电子签章配置
 * 爱签 SDK 签名需使用 RSA 私钥（PKCS#8 格式），不能使用公钥，否则会报 InvalidKeySpecException。
 */
@Slf4j
@Data
@Component
@ConfigurationProperties(prefix = "netsign")
public class NetSignProperties {

    /**
     * API 地址。按 profile 切换：dev -> https://bprev.asign.cn/（测试），prod -> https://gapi.asign.cn/（生产）
     */
    private String apiAddress = "https://gapi.asign.cn/";

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 私钥：PKCS#8 格式的 Base64 字符串（无 PEM 头尾）。
     * 与 privateKeyPath 二选一；若配置了 privateKeyPath 则优先从文件加载。
     */
    private String privateKey;

    /**
     * 私钥文件路径（PEM 或纯 Base64 文件）。
     * 若配置此项，启动时会从此文件读取私钥并覆盖 privateKey；PEM 格式会自动去掉 -----BEGIN/END----- 行。
     */
    private String privateKeyPath;

    /**
     * 合同文件路径（系统合同文件，创建合同时使用）
     */
    private String contractFilePath;

    /**
     * 合同模板编号（与 contractFilePath 二选一，优先使用模板）
     */
    private String templateNo;

    /**
     * 合同创建/签署回调通知地址（demo 中 createContract 的 notifyUrl）
     */
    private String notifyUrl;

    @PostConstruct
    public void loadPrivateKeyFromPath() {
        if (!StringUtils.hasText(privateKeyPath)) {
            return;
        }
        try {
            Path path = Paths.get(privateKeyPath);
            if (!Files.isRegularFile(path)) {
                log.warn("netsign.private-key-path 文件不存在或不可读: {}", privateKeyPath);
                return;
            }
            String content = Files.readAllLines(path).stream()
                    .filter(line -> !line.startsWith("-----BEGIN") && !line.startsWith("-----END"))
                    .map(String::trim)
                    .collect(Collectors.joining());
            if (StringUtils.hasText(content)) {
                this.privateKey = content;
                log.info("已从文件加载爱签私钥: {}, 长度 {} 字符", privateKeyPath, content.length());
            } else {
                log.warn("爱签私钥文件内容为空（无有效 Base64 行）: {}", privateKeyPath);
            }
        } catch (Exception e) {
            log.error("从文件加载爱签私钥失败: {}", privateKeyPath, e);
        }
    }
}
