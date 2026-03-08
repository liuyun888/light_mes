package cn.c2p.mes.module.backend.controller.admin.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.netsign.AddSignerReqVO;
import cn.c2p.mes.module.backend.service.netsign.NetSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MEMBER_TOKEN_INVALID;

/**
 * 会员端 - 电子签章 Controller
 */
@Tag(name = "会员端 - 电子签章")
@RestController
@RequestMapping("/member/netsign")
public class NetSignController {

    private static final String MEMBER_TOKEN_KEY_PREFIX = "member_token:";

    @Resource
    private NetSignService netSignService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 完成签约流程（包含：添加用户、创建合同、添加签署方）
     */
    @PostMapping("/complete-sign-flow")
    @Operation(summary = "完成签约流程")
    public CommonResult<String> completeSignFlow(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = null;
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if (token == null || token.isEmpty()) {
            return CommonResult.error(9003, "请先登录");
        }
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        Long userId = Long.parseLong(userIdStr);
        String signUrl = netSignService.completeSignFlow(userId);
        return success(signUrl);
    }

    /**
     * 下载合同
     */
    @GetMapping("/download-contract")
    @Operation(summary = "下载合同")
    public CommonResult<String> downloadContract(@RequestParam("contractNo") String contractNo) {
        String contractData = netSignService.downloadContract(contractNo);
        return success(contractData);
    }

    /**
     * 下载合同并上传到S3，保存URL
     */
    @PostMapping("/download-and-upload-contract")
    @Operation(summary = "下载合同并上传到S3")
    public CommonResult<String> downloadAndUploadContract(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = null;
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if (token == null || token.isEmpty()) {
            return CommonResult.error(9003, "请先登录");
        }
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        Long userId = Long.parseLong(userIdStr);
        String s3Url = netSignService.downloadAndUploadContract(userId);
        return success(s3Url);
    }
}
