package cn.c2p.mes.module.backend.job;

import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.quartz.core.handler.JobHandler;
import cn.c2p.mes.framework.tenant.core.job.TenantJob;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowMapper;
import cn.c2p.mes.module.backend.service.commissionflow.CommissionFlowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 佣金流水状态查询定时任务
 * 定时查询「处理中」状态的保服流水状态，并自动更新
 *
 * @author QQ
 */
@Slf4j
@Component
public class CommissionFlowStatusQueryJob implements JobHandler {

    @Resource
    private CommissionFlowMapper commissionFlowMapper;

    @Resource
    private CommissionFlowService commissionFlowService;

    @Override
    @TenantJob // 标记多租户，任务会为每个租户自动执行
    public String execute(String param) throws Exception {
        log.info("【定时任务】开始查询「处理中」状态的保服流水状态");
        try {
            // 查询所有状态为「处理中(1)」的流水
            List<CommissionFlowDO> processingFlows = commissionFlowMapper.selectList(
                    new LambdaQueryWrapperX<CommissionFlowDO>()
                            .eq(CommissionFlowDO::getStatus, 1)
                            .isNotNull(CommissionFlowDO::getSentBusinessNo) // 必须有业务单号才能查询
                            .ne(CommissionFlowDO::getSentBusinessNo, "") // 排除空字符串
            );

            if (processingFlows == null || processingFlows.isEmpty()) {
                log.info("【定时任务】没有需要查询的「处理中」流水");
                return "【定时任务】没有需要查询的「处理中」流水";
            }

            log.info("【定时任务】找到 {} 条「处理中」流水，开始查询保服状态", processingFlows.size());

            int successCount = 0;
            int failCount = 0;

            for (CommissionFlowDO flow : processingFlows) {
                try {
                    commissionFlowService.queryPaymentStatus(flow.getId());
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    log.warn("【定时任务】查询流水 {} 状态失败: {}", flow.getId(), e.getMessage());
                }
            }

            log.info("【定时任务】查询完成，成功: {}, 失败: {}", successCount, failCount);
            return "【定时任务】查询完成，成功: "+successCount+", 失败: "+failCount;
        } catch (Exception e) {
            log.error("【定时任务】查询保服流水状态异常", e);
            return "【定时任务】执行异常："+e;
        }

    }
}
