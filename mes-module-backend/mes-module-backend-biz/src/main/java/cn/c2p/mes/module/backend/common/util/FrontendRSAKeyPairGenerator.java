package cn.c2p.mes.module.backend.common.util;

import java.io.FileOutputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

public class FrontendRSAKeyPairGenerator {
    public static void main(String[] args) throws Exception {
        // 生成密钥对
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair pair = keyGen.generateKeyPair();

        // 获取公钥和私钥
        String publicKeyEncoded = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());
        String privateKeyEncoded = Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());

        // 保存公钥和私钥到文件
        try (FileOutputStream fos = new FileOutputStream("frontend_public_key.pem")) {
            fos.write(publicKeyEncoded.getBytes());
        }

        try (FileOutputStream fos = new FileOutputStream("frontend_private_key.pem")) {
            fos.write(privateKeyEncoded.getBytes());
        }

        System.out.println("Frontend Public Key:\n" + publicKeyEncoded);
        System.out.println("Frontend Private Key:\n" + privateKeyEncoded);
    }
}
