package cn.c2p.mes.module.backend.common.controller;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.backend.common.config.RSAKeyConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@RestController
public class KeyController {

    @Autowired
    private RSAKeyConfig rsaKeyConfig;

    @GetMapping("admin-api/api/public-key")
    public CommonResult<String> getPublicKey() {
        // 获取后端公钥的 Base64 编码
        String publicKeyBase64 = Base64.getEncoder().encodeToString(rsaKeyConfig.getPublicKey().getEncoded());

        // 构建 PEM 格式的公钥
        String publicKeyPEM = "-----BEGIN PUBLIC KEY-----\n" +
                chunkString(publicKeyBase64, 64) +
                "\n-----END PUBLIC KEY-----";

        return success(publicKeyPEM);
    }

    @GetMapping("admin-api/api/frontend-public-key")
    public  CommonResult<String> getFrontendPublicKey() {
        // 获取前端公钥的 Base64 编码
        String frontendPublicKeyBase64 = Base64.getEncoder().encodeToString(rsaKeyConfig.getFrontendPublicKey().getEncoded());

        // 构建 PEM 格式的前端公钥
        String frontendPublicKeyPEM = "-----BEGIN PUBLIC KEY-----\n" +
                chunkString(frontendPublicKeyBase64, 64) +
                "\n-----END PUBLIC KEY-----";

        return success(frontendPublicKeyPEM);
    }

    // 辅助方法：将字符串按指定长度分块
    private String chunkString(String str, int chunkSize) {
        StringBuilder sb = new StringBuilder();
        int index = 0;
        while (index < str.length()) {
            sb.append(str, index, Math.min(index + chunkSize, str.length()));
            sb.append("\n");
            index += chunkSize;
        }
        return sb.toString().trim();
    }
}
