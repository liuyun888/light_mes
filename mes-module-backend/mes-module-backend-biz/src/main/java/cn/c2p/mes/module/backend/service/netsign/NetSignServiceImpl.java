package cn.c2p.mes.module.backend.service.netsign;

import cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil;
import cn.c2p.mes.framework.common.util.json.JsonUtils;
import cn.c2p.mes.module.backend.common.config.NetSignProperties;
import cn.c2p.mes.module.backend.controller.admin.member.vo.netsign.*;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;
import cn.c2p.mes.module.infra.service.file.FileService;
import com.ancun.netsign.client.NetSignClient;
import com.ancun.netsign.model.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 电子签章服务实现（对齐爱签 SDK 3.x demo）
 */
@Slf4j
@Service
public class NetSignServiceImpl implements NetSignService {

    @Resource
    private NetSignProperties netSignProperties;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private FileService fileService;

    private NetSignClient getClient() {
        return new NetSignClient(
                netSignProperties.getApiAddress(),
                netSignProperties.getAppId(),
                netSignProperties.getPrivateKey()
        );
    }

    @Override
    public String addPersonalUser(AddPersonalUserReqVO reqVO) {
        NetSignClient client = getClient();
        UserInput input = new UserInput();
        input.setAccount(reqVO.getAccount());
        if (StringUtils.hasText(reqVO.getSerialNo())) {
            input.setSerialNo(reqVO.getSerialNo());
            // 传了 serialNo 时以爱签实名认证记录为准，name/idCard 可忽略
        }
        input.setName(reqVO.getName());
        input.setIdCard(reqVO.getIdCard());
        input.setIdCardType(reqVO.getIdCardType() != null ? reqVO.getIdCardType() : 1);
        input.setMobile(reqVO.getMobile());
        input.setIsNotice(0);
        input.setIsSignPwdNotice(0);

        try {
            log.info("[爱签-添加个人用户V2] 请求报文: {}", JsonUtils.toJsonString(input));
            // 使用 addPersonalUserV2 接口（爱签要求）
            ApiRespBody<UserSeal> resp = client.addPersonalUserV2(input);
            log.info("[爱签-添加个人用户V2] 返回报文: code={}, msg={}, data={}", resp.getCode(), resp.getMsg(), JsonUtils.toJsonString(resp.getData()));
            if (!resp.success()) {
                // 100021：用户已存在（已通过人脸认证添加过），允许后续签约流程继续
                if (resp.getCode() == 100021) {
                    log.info("添加个人用户：用户已存在（code=100021），继续签约流程");
                    return null;
                }
                log.error("添加个人用户失败：code={}, msg={}", resp.getCode(), resp.getMsg());
                throw ServiceExceptionUtil.exception0(100500, "添加个人用户失败：" + resp.getMsg());
            }
            UserSeal data = resp.getData();
            return data != null ? data.getSealNo() : null;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            log.error("添加个人用户异常", e);
            throw ServiceExceptionUtil.exception0(100500, "添加个人用户异常：" + e.getMessage());
        }
    }

    @Override
    public String createContract(CreateContractReqVO reqVO) {
        NetSignClient client = getClient();
        ContractInput contractInput = new ContractInput();
        contractInput.setContractNo(reqVO.getContractNo());
        contractInput.setContractName(reqVO.getContractName());
        contractInput.setValidityTime(reqVO.getValidityTime() != null ? reqVO.getValidityTime() : 30);
        contractInput.setSignOrder(1); // 无序签约（demo Process.createContract1）
        if (StringUtils.hasText(netSignProperties.getNotifyUrl())) {
            contractInput.setNotifyUrl(netSignProperties.getNotifyUrl());
        }

        List<File> tempFiles = new ArrayList<>();

        try {
            // 1）模板创建（demo ContractTest.createContract、Process.createContract1）
            if (StringUtils.hasText(netSignProperties.getTemplateNo())) {
                List<ContractInput.Template> templates = new ArrayList<>();
                ContractInput.Template t = new ContractInput.Template();
                t.setTemplateNo(netSignProperties.getTemplateNo());
                t.setFillData(Collections.emptyMap());
                templates.add(t);
                contractInput.setTemplates(templates);
            }
            // 2）上传文件创建：先传 contractFiles，否则用配置的 contractFilePath
            else {
                List<FileDto> files = new ArrayList<>();
                List<MultipartFile> multipartFiles = reqVO.getContractFiles();
                if (multipartFiles != null && !multipartFiles.isEmpty()) {
                    for (MultipartFile mf : multipartFiles) {
                        String suffix = mf.getOriginalFilename();
                        if (suffix != null && suffix.contains(".")) {
                            suffix = suffix.substring(suffix.lastIndexOf('.'));
                        } else {
                            suffix = ".tmp";
                        }
                        if (suffix == null || suffix.length() < 3) {
                            suffix = ".tmp";
                        }
                        File tmp = File.createTempFile("netsign_", suffix);
                        mf.transferTo(tmp);
                        tempFiles.add(tmp);
                        FileDto dto = new FileDto();
                        dto.setFilePath(tmp.getAbsolutePath());
                        dto.setFileName(mf.getOriginalFilename());
                        files.add(dto);
                    }
                } else if (StringUtils.hasText(netSignProperties.getContractFilePath())) {
                    File f = new File(netSignProperties.getContractFilePath());
                    if (f.exists()) {
                        FileDto dto = new FileDto();
                        dto.setFilePath(f.getAbsolutePath());
                        dto.setFileName(f.getName());
                        files.add(dto);
                    }
                }
                if (!files.isEmpty()) {
                    contractInput.setContractFiles(files);
                }
            }

            if (contractInput.getTemplates() == null && (contractInput.getContractFiles() == null || contractInput.getContractFiles().isEmpty())) {
                throw ServiceExceptionUtil.exception0(100500, "创建合同失败：请配置 templateNo、contractFilePath 或上传合同文件");
            }

            ApiRespBody<ContractOutput> resp = client.createContract(contractInput);
            if (!resp.success()) {
                log.error("创建合同失败：code={}, msg={}", resp.getCode(), resp.getMsg());
                throw ServiceExceptionUtil.exception0(100500, "创建合同失败：" + resp.getMsg());
            }
            ContractOutput out = resp.getData();
            return out != null ? out.getPreviewUrl() : null;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            log.error("创建合同异常", e);
            throw ServiceExceptionUtil.exception0(100500, "创建合同异常：" + e.getMessage());
        } finally {
            for (File tmp : tempFiles) {
                try {
                    tmp.delete();
                } catch (Exception ignore) {
                }
            }
        }
    }

    @Override
    public String addSigner(AddSignerReqVO reqVO) {
        NetSignClient client = getClient();
        List<ContractUserInput> userInputList = new ArrayList<>();
        ContractUserInput cu = new ContractUserInput();
        cu.setContractNo(reqVO.getContractNo());
        cu.setAccount(reqVO.getAccount());
        cu.setSignType(2); // 2-无感签章 3-有感（demo ContractTest.addSignerTest）
        cu.setSignOrder(1);
        cu.setIsNotice(0);

        List<UserSignStrategyInput> strategyInputs = new ArrayList<>();
        UserSignStrategyInput strategy = new UserSignStrategyInput();
        strategy.setAttachNo(1);
        strategy.setLocationMode(2); // 2-坐标签章（demo）
        strategy.setSignPage(1);
        strategy.setSignX(0.8);
        strategy.setSignY(0.2);
        strategyInputs.add(strategy);
        cu.setSignStrategyList(strategyInputs);
        userInputList.add(cu);

        try {
            ApiRespBody<ContractOutput> resp = client.addSigner(userInputList);
            if (!resp.success()) {
                log.error("添加签署方失败：code={}, msg={}", resp.getCode(), resp.getMsg());
                throw ServiceExceptionUtil.exception0(100500, "添加签署方失败：" + resp.getMsg());
            }
            ContractOutput data = resp.getData();
            if (data != null && data.getSignUser() != null && !data.getSignUser().isEmpty()) {
                return data.getSignUser().get(0).getSignUrl();
            }
            return null;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            log.error("添加签署方异常", e);
            throw ServiceExceptionUtil.exception0(100500, "添加签署方异常：" + e.getMessage());
        }
    }

    @Override
    public String downloadContract(String contractNo) {
        NetSignClient client = getClient();
        File tempFile = null;
        try {
            tempFile = File.createTempFile("netsign_dl_", ".pdf");
            ApiRespBody<DownloadContractOutput> resp = client.downloadContract(contractNo, 1, tempFile.getAbsolutePath());
            if (!resp.success()) {
                log.error("下载合同失败：code={}, msg={}", resp.getCode(), resp.getMsg());
                throw ServiceExceptionUtil.exception0(100500, "下载合同失败：" + resp.getMsg());
            }
            DownloadContractOutput data = resp.getData();
            if (data != null && StringUtils.hasText(data.getBase64Data())) {
                return data.getBase64Data();
            }
            if (tempFile.exists() && tempFile.length() > 0) {
                byte[] bytes = Files.readAllBytes(tempFile.toPath());
                return Base64.getEncoder().encodeToString(bytes);
            }
            return null;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            log.error("下载合同异常", e);
            throw ServiceExceptionUtil.exception0(100500, "下载合同异常：" + e.getMessage());
        } finally {
            if (tempFile != null) {
                try {
                    tempFile.delete();
                } catch (Exception ignore) {
                }
            }
        }
    }

    @Override
    public PersonFaceAuthResult getPersonFaceAuthUrl(String realName, String idCardNo) {
        if (!StringUtils.hasText(realName) || !StringUtils.hasText(idCardNo)) {
            throw ServiceExceptionUtil.exception0(100500, "真实姓名和身份证号不能为空");
        }

        NetSignClient client = getClient();
        AuthInput input = new AuthInput();
        input.setRealName(realName.trim());
        input.setIdCardNo(idCardNo.trim());
        input.setFaceAuthMode(4); // 微信小程序端（爱签要求）
        input.setShowResult(1);   // 展示认证结果页

        // 微信小程序 web-view：不传 redirectUrl（或传空），爱签才会通过 postMessage 回传结果；
        // 若传了 redirectUrl，爱签会跳转该 H5 页，小程序端收不到 @message 事件
        // input.setRedirectUrl(...);  // 不设置，留空

        try {
            log.info("[爱签-个人人脸活体认证] 请求报文: {}", JsonUtils.toJsonString(input));
            ApiRespBody<AuthOutput> resp = client.personAuthFace(input);
            log.info("[爱签-个人人脸活体认证] 返回报文: code={}, msg={}, data={}", resp.getCode(), resp.getMsg(), resp.getData() != null ? JsonUtils.toJsonString(resp.getData()) : null);
            if (!resp.success()) {
                log.error("个人人脸活体认证获取链接失败:code={}, msg={}", resp.getCode(), resp.getMsg());
                throw ServiceExceptionUtil.exception0(100500, "获取人脸认证链接失败:" + resp.getMsg());
            }

            AuthOutput data = resp.getData();
            if (data == null || !StringUtils.hasText(data.getFaceUrl()) || !StringUtils.hasText(data.getSerialNo())) {
                throw ServiceExceptionUtil.exception0(100500, "人脸认证返回数据不完整");
            }

            return new PersonFaceAuthResult(data.getFaceUrl(), data.getSerialNo());
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            log.error("个人人脸活体认证异常", e);
            throw ServiceExceptionUtil.exception0(100500, "获取人脸认证链接异常:" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPersonalUserBySerial(Long userId, String serialNo, String realName, String idCardNumber, String mobile, String bankCardNo, String openBank) {
        if (!StringUtils.hasText(serialNo)) {
            throw ServiceExceptionUtil.exception0(100500, "实名认证流水号不能为空");
        }
        AddPersonalUserReqVO addUserReq = new AddPersonalUserReqVO();
        addUserReq.setAccount(String.valueOf(userId));
        addUserReq.setSerialNo(serialNo);
        addUserReq.setMobile(StringUtils.hasText(mobile) ? mobile.trim() : null);
        addPersonalUser(addUserReq);
        log.info("凭流水号添加个人用户成功，userId={}, serialNo={}", userId, serialNo);

        // 可选：更新本系统用户实名信息（银行卡号加密存储）
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        if (userInfo != null) {
            boolean updated = false;
            if (StringUtils.hasText(realName)) {
                userInfo.setRealName(realName.trim());
                updated = true;
            }
            if (StringUtils.hasText(idCardNumber)) {
                userInfo.setIdCardNumber(idCardNumber.trim());
                updated = true;
            }
            if (StringUtils.hasText(mobile)) {
                userInfo.setMobile(mobile.trim());
                updated = true;
            }
            if (StringUtils.hasText(bankCardNo)) {
                userInfo.setBankCardNo(bankCardNo.trim());
                updated = true;
            }
            if (StringUtils.hasText(openBank)) {
                userInfo.setOpenBank(openBank.trim());
                updated = true;
            }
            // 凭流水号添加个人表示人脸认证已通过，标记已人脸
            userInfo.setIsFaceVerified(true);
            updated = true;
            if (updated) {
                userInfoMapper.updateById(userInfo);
                log.info("已更新用户实名信息并标记已人脸，userId={}", userId);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String completeSignFlow(Long userId) {
        return completeSignFlow(userId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String completeSignFlow(Long userId, String serialNo) {
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        if (userInfo == null) {
            throw ServiceExceptionUtil.exception(USER_INFO_NOT_EXISTS);
        }
        // 无 serialNo 时使用用户已提交的实名信息（平台方自行认证）；有 serialNo 时以爱签认证记录为准
        if (!StringUtils.hasText(userInfo.getRealName()) || !StringUtils.hasText(userInfo.getIdCardNumber())) {
            throw ServiceExceptionUtil.exception0(100500, "请先完成实名认证（填写真实姓名、身份证号、手机号）后再进行签约");
        }

        AddPersonalUserReqVO addUserReq = new AddPersonalUserReqVO();
        addUserReq.setAccount(String.valueOf(userId));
        if (StringUtils.hasText(serialNo)) {
            addUserReq.setSerialNo(serialNo);
        }
        addUserReq.setName(userInfo.getRealName());
        addUserReq.setIdCard(userInfo.getIdCardNumber());
        addUserReq.setIdCardType(1);
        addUserReq.setMobile(userInfo.getMobile());
        String sealNo = addPersonalUser(addUserReq);
        log.info("添加个人用户成功，sealNo={}", sealNo);

        String contractNo = "CONTRACT_" + userId + "_" + System.currentTimeMillis();
        CreateContractReqVO createContractReq = new CreateContractReqVO();
        createContractReq.setContractNo(contractNo);
        createContractReq.setContractName("轻MES服务协议");
        createContractReq.setValidityTime(30);
        String previewUrl = createContract(createContractReq);
        log.info("创建合同成功，contractNo={}, previewUrl={}", contractNo, previewUrl);

        AddSignerReqVO addSignerReq = new AddSignerReqVO();
        addSignerReq.setContractNo(contractNo);
        addSignerReq.setAccount(String.valueOf(userId));
        String signUrl = addSigner(addSignerReq);
        log.info("添加签署方成功，signUrl={}", signUrl);

        userInfo.setContractNo(contractNo);
        // 签约流程完成，标记已签约、已人脸（重新认证签约后可领取任务）
        userInfo.setIsFaceVerified(true);
        userInfoMapper.updateById(userInfo);

        return signUrl;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String downloadAndUploadContract(Long userId) {
        UserInfoDO userInfo = userInfoMapper.selectById(userId);
        if (userInfo == null) {
            throw ServiceExceptionUtil.exception(USER_INFO_NOT_EXISTS);
        }
        if (!StringUtils.hasText(userInfo.getContractNo())) {
            throw ServiceExceptionUtil.exception0(100500, "用户合同编号为空，请先完成签约流程");
        }

        String contractBase64 = downloadContract(userInfo.getContractNo());
        if (!StringUtils.hasText(contractBase64)) {
            throw ServiceExceptionUtil.exception0(100500, "下载合同失败，合同数据为空");
        }

        byte[] contractBytes;
        try {
            contractBytes = Base64.getDecoder().decode(contractBase64);
        } catch (Exception e) {
            log.error("合同base64解码失败", e);
            throw ServiceExceptionUtil.exception0(100500, "合同base64解码失败：" + e.getMessage());
        }

        String fileName = "contract_" + userId + "_" + System.currentTimeMillis() + ".pdf";
        String path = "contracts/" + userId + "/" + fileName;
        String s3Url;
        try {
            s3Url = fileService.createFile(fileName, path, contractBytes);
            log.info("合同上传S3成功，userId={}, s3Url={}", userId, s3Url);
        } catch (Exception e) {
            log.error("合同上传S3失败", e);
            throw ServiceExceptionUtil.exception0(100500, "合同上传S3失败：" + e.getMessage());
        }

        userInfo.setContractUrl(s3Url);
        userInfoMapper.updateById(userInfo);
        log.info("合同URL保存成功，userId={}, contractUrl={}", userId, s3Url);

        return s3Url;
    }
}
