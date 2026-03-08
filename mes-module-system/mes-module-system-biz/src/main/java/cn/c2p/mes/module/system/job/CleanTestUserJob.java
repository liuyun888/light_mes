package cn.c2p.mes.module.system.job;

import cn.c2p.mes.framework.quartz.core.handler.JobHandler;
import cn.c2p.mes.framework.tenant.core.aop.TenantIgnore;
import cn.c2p.mes.framework.tenant.core.context.TenantContextHolder;
import cn.c2p.mes.framework.tenant.core.job.TenantJob;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import cn.c2p.mes.module.system.dal.mysql.user.AdminUserMapper;
import cn.c2p.mes.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 清理测试账号
 * @author A
 */
@Component
@Slf4j
public class CleanTestUserJob implements JobHandler {
    @Resource
    private AdminUserService userService;

    /**
     * 清理超过（14）天的测试账号
     */
    private static final Integer JOB_CLEAN_RETAIN_DAY = 14;

    /**
     * 每次删除间隔的条数，如果值太高可能会造成数据库的压力过大
     */
    private static final Integer DELETE_LIMIT = 100;

    @Override
    @TenantIgnore
    public String execute(String param) {
        Integer count = userService.cleanTestUser(JOB_CLEAN_RETAIN_DAY, DELETE_LIMIT);
        log.info("[execute][定时执行清理测试账号数量 ({}) 个]", count);
        return String.format("定时执行清理测试账号数量 %s 个", count);
    }


}
