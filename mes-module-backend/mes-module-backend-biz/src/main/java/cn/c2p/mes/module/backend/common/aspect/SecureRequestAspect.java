package cn.c2p.mes.module.backend.common.aspect;

import cn.c2p.mes.module.backend.common.annotation.SecureRequest;
import cn.c2p.mes.module.backend.common.service.EncryptionService;
import cn.c2p.mes.module.backend.common.service.NonceService;
import cn.c2p.mes.module.backend.common.controller.dto.SecureDataRequestDTO;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

/**
 * @author A
 */
@Aspect
@Component
public class SecureRequestAspect {

    private final EncryptionService encryptionService;
    private final NonceService nonceService;

    public SecureRequestAspect(EncryptionService encryptionService, NonceService nonceService) {
        this.encryptionService = encryptionService;
        this.nonceService = nonceService;
    }

    @Around("@annotation(secureRequest)")
    public Object secureRequestHandler(ProceedingJoinPoint joinPoint, SecureRequest secureRequest) throws Throwable {
        Object[] args = joinPoint.getArgs();

        if (args.length != 1 || !(args[0] instanceof SecureDataRequestDTO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request parameters.");
        }

        SecureDataRequestDTO request = (SecureDataRequestDTO) args[0];

        String encryptedData = request.getEncryptedData();
        String signature = request.getSignature();
        String nonce = request.getNonce();
        String timestampStr = request.getTimestamp();

        // 校验参数是否齐全
        if (encryptedData == null || signature == null || nonce == null || timestampStr == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required parameters.");
        }

        // 校验时间戳
        long timestamp;
        try {
            timestamp = Long.parseLong(timestampStr);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid timestamp format.");
        }

        long currentTime = System.currentTimeMillis();
        // 5分钟
        if (currentTime - timestamp > 5 * 60 * 1000) {
            throw new ResponseStatusException(HttpStatus.REQUEST_TIMEOUT, "Request timestamp expired.");
        }

        // 校验签名
        String dataToVerify = encryptedData + timestampStr + nonce;
        if (!encryptionService.verifySignature(dataToVerify, signature)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid signature.");
        }

        // 校验流水号唯一性
        boolean isTransactional = secureRequest.isTransactional();
        if (isTransactional) {
            boolean isUnique = nonceService.isNonceUnique(nonce, true);
            if (!isUnique) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate nonce.");
            }
        } else {
            // 仅记录，不校验
            nonceService.isNonceUnique(nonce, false);
        }

        // 解密数据
        String decryptedData;
        try {
            decryptedData = encryptionService.decrypt(encryptedData);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decryption failed.");
        }

        // 将解密后的数据设置回请求对象（覆盖 encryptedData 字段）
        request.setEncryptedData(decryptedData);

        // 继续执行目标方法
        return joinPoint.proceed();
    }
}

