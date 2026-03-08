package cn.c2p.mes.module.backend.controller.app.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.json.JsonUtils;
import cn.c2p.mes.module.backend.controller.admin.member.vo.netsign.AddPersonBySerialReqVO;
import cn.c2p.mes.module.backend.controller.admin.member.vo.netsign.PersonFaceAuthResult;
import cn.c2p.mes.module.backend.controller.admin.member.vo.netsign.PersonFaceAuthUrlReqVO;
import cn.c2p.mes.module.backend.service.netsign.NetSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MEMBER_TOKEN_INVALID;

/**
 * 小程序端 - 电子签章 Controller（/app-api 前缀，使用 member_token）
 */
@Tag(name = "小程序端 - 电子签章")
@RestController
@RequestMapping("/member/netsign")
public class AppMemberNetSignController {

    private static final Logger log = LoggerFactory.getLogger(AppMemberNetSignController.class);
    private static final String MEMBER_TOKEN_KEY_PREFIX = "member_token:";

    @Resource
    private NetSignService netSignService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 完成签约流程（添加用户、创建合同、添加签署方），返回签署链接。
     * 两种方式：1）不传 serialNo：使用小程序内已提交的实名信息（member/userinfo/update），平台方自行认证；
     * 2）传 serialNo：使用爱签实名认证流水号（先调爱签 personalIdentify/personalIdentifyH5 获得）。
     */
    @PostMapping("/complete-sign-flow")
    @Operation(summary = "完成签约流程（不传 serialNo 时使用已提交的实名信息）")
    public CommonResult<String> completeSignFlow(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Parameter(description = "爱签实名认证流水号（可选），不传则使用用户已提交的实名信息进行平台方认证")
            @RequestParam(value = "serialNo", required = false) String serialNo) {
        String token = parseToken(authorization);
        if (token == null) {
            return CommonResult.error(9003, "请先登录");
        }
        Long userId = getUserIdFromToken(token);
        String signUrl = netSignService.completeSignFlow(userId, serialNo);
        return success(signUrl);
    }

    /**
     * 下载合同（base64）
     */
    @GetMapping("/download-contract")
    @Operation(summary = "下载合同")
    public CommonResult<String> downloadContract(@RequestParam("contractNo") String contractNo) {
        String contractData = netSignService.downloadContract(contractNo);
        return success(contractData);
    }

    /**
     * 个人人脸活体认证：获取爱签人脸认证 H5 链接与流水号（新用户先调此接口，再调添加个人用户）。
     */
    @PostMapping("/person-face-auth-url")
    @Operation(summary = "获取个人人脸活体认证链接与流水号")
    public CommonResult<PersonFaceAuthResult> getPersonFaceAuthUrl(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody PersonFaceAuthUrlReqVO req) {
        log.info("[个人人脸活体认证] 请求报文: {}", JsonUtils.toJsonString(req));
        String token = parseToken(authorization);
        if (token == null) {
            CommonResult<PersonFaceAuthResult> err = CommonResult.error(9003, "请先登录");
            log.info("[个人人脸活体认证] 返回报文: {}", JsonUtils.toJsonString(err));
            return err;
        }
        PersonFaceAuthResult result = netSignService.getPersonFaceAuthUrl(req.getRealName(), req.getIdCardNo());
        CommonResult<PersonFaceAuthResult> res = success(result);
        log.info("[个人人脸活体认证] 返回报文: {}", JsonUtils.toJsonString(res));
        return res;
    }

    /**
     * 凭实名认证流水号添加个人用户（V2），并可选更新本系统用户实名信息。
     * 新用户在人脸活体认证完成后调用此接口，再进入签约页。
     */
    @PostMapping("/add-person-by-serial")
    @Operation(summary = "凭流水号添加个人用户并更新本系统实名信息")
    public CommonResult<Boolean> addPersonBySerial(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody AddPersonBySerialReqVO req) {
        log.info("[添加个人用户V2] 请求报文: {}", JsonUtils.toJsonString(req));
        String token = parseToken(authorization);
        if (token == null) {
            CommonResult<Boolean> err = CommonResult.error(9003, "请先登录");
            log.info("[添加个人用户V2] 返回报文: {}", JsonUtils.toJsonString(err));
            return err;
        }
        Long userId = getUserIdFromToken(token);
        netSignService.addPersonalUserBySerial(
                userId,
                req.getSerialNo(),
                req.getRealName(),
                req.getIdCardNumber(),
                req.getMobile(),
                req.getBankCardNo(),
                req.getOpenBank());
        CommonResult<Boolean> res = success(true);
        log.info("[添加个人用户V2] 返回报文: {}", JsonUtils.toJsonString(res));
        return res;
    }

    /**
     * 下载合同并上传到 S3，保存 URL 到用户
     */
    @PostMapping("/download-and-upload-contract")
    @Operation(summary = "下载合同并上传到S3")
    public CommonResult<String> downloadAndUploadContract(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = parseToken(authorization);
        if (token == null) {
            return CommonResult.error(9003, "请先登录");
        }
        Long userId = getUserIdFromToken(token);
        String s3Url = netSignService.downloadAndUploadContract(userId);
        return success(s3Url);
    }

    private String parseToken(String authorization) {
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            String t = authorization.substring(7);
            return StringUtils.hasText(t) ? t : null;
        }
        return null;
    }

    private Long getUserIdFromToken(String token) {
        String tokenKey = MEMBER_TOKEN_KEY_PREFIX + token;
        String userIdStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw exception(MEMBER_TOKEN_INVALID);
        }
        return Long.parseLong(userIdStr);
    }
}
