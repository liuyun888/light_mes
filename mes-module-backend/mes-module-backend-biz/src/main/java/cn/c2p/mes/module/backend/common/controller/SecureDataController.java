package cn.c2p.mes.module.backend.common.controller;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.backend.common.annotation.SecureRequest;
import cn.c2p.mes.module.backend.common.controller.dto.SecureDataRequestDTO;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

/**
 * @author A
 */
@RestController
@RequestMapping("/admin-api/api")
public class SecureDataController {

    @PostMapping("/secure-data")
    @SecureRequest(isTransactional = true) // 设置为办理类接口，需要校验 nonce 唯一性
    public CommonResult<String> handleSecureData(@RequestBody SecureDataRequestDTO request) {
        // 已经解密的数据
        String decryptedData = request.getEncryptedData();
        // 业务逻辑处理
        return success("Received and decrypted data: " + decryptedData);
    }

    // 提供公共查询接口示例
    @PostMapping("/secure-query")
    @SecureRequest(isTransactional = false) // 查询接口，仅记录 nonce
    public CommonResult<String> handleSecureQuery(@RequestBody SecureDataRequestDTO request) {
        String decryptedData = request.getEncryptedData();
        // 业务逻辑处理
        return success("Received and decrypted query data: " + decryptedData);
    }
}
