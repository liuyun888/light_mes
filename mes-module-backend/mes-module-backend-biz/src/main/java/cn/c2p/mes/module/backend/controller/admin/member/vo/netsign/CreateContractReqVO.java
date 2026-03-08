package cn.c2p.mes.module.backend.controller.admin.member.vo.netsign;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Schema(description = "会员端 - 创建合同 Request VO")
@Data
public class CreateContractReqVO {

    @Schema(description = "合同ID，合同唯一编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "合同编号不能为空")
    private String contractNo;

    @Schema(description = "合同名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "合同名称不能为空")
    private String contractName;

    @Schema(description = "合同签署剩余天数", example = "30")
    private Integer validityTime;

    @Schema(description = "合同文件列表")
    private List<MultipartFile> contractFiles;
}
