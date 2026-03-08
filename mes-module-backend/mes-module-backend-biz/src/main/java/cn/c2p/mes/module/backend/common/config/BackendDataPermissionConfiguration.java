package cn.c2p.mes.module.backend.common.config;

import cn.c2p.mes.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * backend 模块的数据权限 Configuration
 */
@Configuration(proxyBeanMethods = false)
public class BackendDataPermissionConfiguration {

    @Bean
    public DeptDataPermissionRuleCustomizer backendDeptDataPermissionRuleCustomizer() {
        return rule -> rule.addDeptColumn(WorkTaskDO.class);
    }
}
