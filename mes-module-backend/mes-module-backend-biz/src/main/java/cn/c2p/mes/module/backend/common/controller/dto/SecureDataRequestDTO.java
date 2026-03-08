package cn.c2p.mes.module.backend.common.controller.dto;


import lombok.Data;

/**
 * @author A
 */
@Data
public class SecureDataRequestDTO {
    private String encryptedData;
    private String signature;
    private String nonce;
    private String timestamp;
}

