package cn.c2p.mes.module.system.job;

import cn.c2p.mes.framework.quartz.core.handler.JobHandler;
import cn.c2p.mes.framework.tenant.core.context.TenantContextHolder;
import cn.c2p.mes.framework.tenant.core.job.TenantJob;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.dal.mysql.dept.DeptMapper;
import cn.c2p.mes.module.system.dal.mysql.user.AdminUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DeptBalanceJob implements JobHandler {

    @Resource
    private AdminUserMapper adminUserMapper;

    @Resource
    private DeptMapper deptMapper;

    @Override
    @TenantJob // 标记多租户
    public String execute(String param) {
        System.out.println("当前租户：" + TenantContextHolder.getTenantId());
        // 查询需要返还余额的三级机构  预付款的机构不返还
        List<DeptDO> returnDept = deptMapper.selectList(new LambdaQueryWrapper<DeptDO>()
                .eq(DeptDO::getIsReturn, 1).ne(DeptDO::getBusinessTypeId, 151));
        for (DeptDO dept : returnDept) {
            if (dept.getIsReturn().equals(1) && dept.getInstitutionalBalance().compareTo(BigDecimal.ZERO) > 0) {
                // 获取上级机构
                DeptDO parentDept = deptMapper.selectById(dept.getParentId());
                if (parentDept != null) {
                    // 增加上级机构余额
                    parentDept.setInstitutionalBalance(parentDept.getInstitutionalBalance().add(dept.getInstitutionalBalance()));
                    deptMapper.updateById(parentDept);

                    // 减少当前机构余额
                    dept.setInstitutionalBalance(BigDecimal.ZERO);
                    deptMapper.updateById(dept);
                }
            }
        }
        return "DeptBalanceJob execute";
    }
}
