package cn.c2p.mes.module.backend.common.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class RSAKeyConfig {

    @Value("${rsa.private-key-path}")
    private String privateKeyPath;

    @Value("${rsa.public-key-path}")
    private String publicKeyPath;

    @Value("${rsa.frontend-public-key-path}")
    private String frontendPublicKeyPath;

    private PrivateKey privateKey;
    private PublicKey publicKey;
    private PublicKey frontendPublicKey;

    @PostConstruct
    public void init() throws Exception {
        // 读取后端公钥
        String publicKeyContent = new String(Files.readAllBytes(Paths.get(publicKeyPath)))
                .replaceAll("\\n", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "");
        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyContent);
        X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(publicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        this.publicKey = keyFactory.generatePublic(pubSpec);

        // 读取后端私钥
        String privateKeyContent = new String(Files.readAllBytes(Paths.get(privateKeyPath)))
                .replaceAll("\\n", "")
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "");
        byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyContent);
        PKCS8EncodedKeySpec privSpec = new PKCS8EncodedKeySpec(privateKeyBytes);
        this.privateKey = keyFactory.generatePrivate(privSpec);

        // 读取前端公钥
        String frontendPublicKeyContent = new String(Files.readAllBytes(Paths.get(frontendPublicKeyPath)))
                .replaceAll("\\n", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "");
        byte[] frontendPublicKeyBytes = Base64.getDecoder().decode(frontendPublicKeyContent);
        X509EncodedKeySpec frontendPubSpec = new X509EncodedKeySpec(frontendPublicKeyBytes);
        this.frontendPublicKey = keyFactory.generatePublic(frontendPubSpec);
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PublicKey getFrontendPublicKey() {
        return frontendPublicKey;
    }
}
