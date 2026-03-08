package cn.c2p.mes.module.backend.common.config;

import cn.hutool.core.util.StrUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 业务配置属性
 * @author liuyun
 */
@Data
@Component
@ConfigurationProperties(prefix = "business")
public class BusinessProperties {

    /**
     * 需要校验机构余额的部门ID列表(逗号分隔)
     */
    private String balanceCheckOrgIds;

    /**
     * 判断部门ID是否需要校验余额
     */
    public boolean needCheckBalance(Long orgId) {
        if (StrUtil.isBlank(balanceCheckOrgIds) || orgId == null) {
            return false;
        }
        List<String> orgIdList = StrUtil.split(balanceCheckOrgIds, ',');
        return orgIdList.contains(String.valueOf(orgId));
    }

    /**
     * 获取需要校验的部门ID集合
     */
    public Set<Long> getBalanceCheckOrgIdSet() {
        Set<Long> orgIdSet = new HashSet<>();
        if (StrUtil.isNotBlank(balanceCheckOrgIds)) {
            List<String> orgIdList = StrUtil.split(balanceCheckOrgIds, ',');
            orgIdList.forEach(id -> {
                try {
                    orgIdSet.add(Long.parseLong(id.trim()));
                } catch (NumberFormatException e) {
                    // 忽略无效的ID
                }
            });
        }
        return orgIdSet;
    }
}
