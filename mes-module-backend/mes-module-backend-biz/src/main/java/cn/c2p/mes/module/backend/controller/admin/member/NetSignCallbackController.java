package cn.c2p.mes.module.backend.controller.admin.member;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;
import cn.c2p.mes.module.backend.service.netsign.NetSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

/**
 * 电子签章回调 Controller
 */
@Slf4j
@Tag(name = "电子签章回调")
@RestController
@RequestMapping("/member/netsign/callback")
public class NetSignCallbackController {

    @Resource
    private NetSignService netSignService;

    @Resource
    private UserInfoMapper userInfoMapper;

    /**
     * 签约完成回调
     * 当合同签署完成后，电子签章平台会调用此接口
     */
    @PostMapping("/sign-completed")
    @Operation(summary = "签约完成回调")
    public String signCompleted(@RequestParam("action") String action,
                                 @RequestParam("contractNo") String contractNo,
                                 @RequestParam("status") String status,
                                 @RequestParam("signTime") String signTime,
                                 @RequestParam("timestamp") String timestamp,
                                 @RequestParam("validityTime") String validityTime,
                                 @RequestParam("sign") String sign) {
        log.info("收到签约完成回调：contractNo={}, status={}, signTime={}", contractNo, status, signTime);

        // 验证签名（根据文档要求）
        // TODO: 实现签名验证逻辑

        // 如果合同状态为2（签署完成），则下载合同并上传到S3
        if ("2".equals(status)) {
            try {
                // 根据contractNo查找用户
                UserInfoDO userInfo = userInfoMapper.selectByContractNo(contractNo);
                if (userInfo != null) {
                    // 异步执行下载和上传，避免回调超时
                    Thread downloadThread = new Thread(() -> {
                        try {
                            netSignService.downloadAndUploadContract(userInfo.getId());
                            log.info("合同下载并上传S3成功，userId={}, contractNo={}", userInfo.getId(), contractNo);
                        } catch (Exception e) {
                            log.error("合同下载并上传S3失败，userId={}, contractNo={}", userInfo.getId(), contractNo, e);
                        }
                    });
                    downloadThread.setDaemon(true);
                    downloadThread.start();
                } else {
                    log.warn("未找到合同对应的用户，contractNo={}", contractNo);
                }
            } catch (Exception e) {
                log.error("处理签约完成回调异常", e);
            }
        }

        // 返回"ok"表示接收回调成功
        return "ok";
    }
}
