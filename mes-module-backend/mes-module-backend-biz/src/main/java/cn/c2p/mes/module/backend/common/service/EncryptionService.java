package cn.c2p.mes.module.backend.common.service;

import cn.c2p.mes.module.backend.common.config.RSAKeyConfig;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.security.KeyFactory;
import java.util.Base64;

/**
 * @author lyk
 */
@Service
public class EncryptionService {

    private final RSAKeyConfig rsaKeyConfig;

    public EncryptionService(RSAKeyConfig rsaKeyConfig) {
        this.rsaKeyConfig = rsaKeyConfig;
    }

    //公钥加密
    public String encrypt(String data) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, rsaKeyConfig.getPublicKey());
        byte[] encryptedBytes = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }


    // 使用私钥解密数据
    public String decrypt(String encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, rsaKeyConfig.getPrivateKey());
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        return new String(decryptedBytes);
    }

    // 验证签名
    public boolean verifySignature(String data, String signatureStr) throws Exception {
        // 获取前端的公钥
        PublicKey frontendPublicKey = getFrontendPublicKey();

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(frontendPublicKey);
        signature.update(data.getBytes());

        byte[] signatureBytes = Base64.getDecoder().decode(signatureStr);
        return signature.verify(signatureBytes);
    }

    // 获取前端的公钥（可以从配置文件或数据库中加载）
    private PublicKey getFrontendPublicKey() throws Exception {
        // 这里假设前端的公钥存储在 src/main/resources/keys/frontend_public_key.pem
        String frontendPublicKeyPath = "E:\\workspace\\保险\\qmsk-mes\\mes-server\\src\\main\\resources\\keys\\frontend_public_key.pem";
        String frontendPublicKeyContent = new String(Files.readAllBytes(Paths.get(frontendPublicKeyPath)))
                .replaceAll("\\n", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "");
        byte[] frontendPublicKeyBytes = Base64.getDecoder().decode(frontendPublicKeyContent);
        X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(frontendPublicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(pubSpec);
    }
}
