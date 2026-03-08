package cn.c2p.mes.module.backend.common.util;

import java.io.FileOutputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

public class RSAKeyPairGenerator {
    public static void main(String[] args) throws Exception {
        // 生成密钥对
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair pair = keyGen.generateKeyPair();

        // 获取公钥和私钥
        PublicKey publicKey = pair.getPublic();
        PrivateKey privateKey = pair.getPrivate();

        // 转为Base64编码
        String publicKeyEncoded = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        String privateKeyEncoded = Base64.getEncoder().encodeToString(privateKey.getEncoded());

        // 保存公钥和私钥到文件
        try (FileOutputStream fos = new FileOutputStream("public_key.pem")) {
            fos.write(publicKeyEncoded.getBytes());
        }

        try (FileOutputStream fos = new FileOutputStream("private_key.pem")) {
            fos.write(privateKeyEncoded.getBytes());
        }

        System.out.println("Public Key:\n" + publicKeyEncoded);
        System.out.println("Private Key:\n" + privateKeyEncoded);
    }
}
