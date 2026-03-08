package cn.c2p.mes.module.backend.controller.admin.member.vo.netsign;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "个人人脸活体认证结果：faceUrl + serialNo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonFaceAuthResult {

    @Schema(description = "人脸识别 H5 链接（微信小程序 webview 打开）")
    private String faceUrl;

    @Schema(description = "实名认证流水号，用于后续添加个人用户（V2）")
    private String serialNo;
}
