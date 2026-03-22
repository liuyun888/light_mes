package cn.c2p.mes.module.mes.service.wageconfig;

import cn.c2p.mes.module.mes.controller.admin.wageconfig.vo.WageConfigSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.wagerule.WageRuleDO;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 根据执行中规则的 dimensions 清洗工价入参中的维度字段（未参与维度置 null）
 */
public final class WageConfigDimensionHelper {

    private WageConfigDimensionHelper() {
    }

    public static List<String> parseDimensions(WageRuleDO rule) {
        if (rule == null || StrUtil.isBlank(rule.getDimensions())) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.parseArray(rule.getDimensions()).toList(String.class).stream()
                    .map(StrUtil::trim)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public static void applyDimensionNulls(WageConfigSaveReqVO vo, List<String> dims) {
        if (!dims.contains("product")) {
            vo.setProductId(null);
        }
        if (!dims.contains("procedure")) {
            vo.setProcedureId(null);
        }
        if (!dims.contains("user")) {
            vo.setUserId(null);
        }
    }
}
