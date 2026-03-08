package cn.c2p.mes.module.backend.dal.mysql.commissionflow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import cn.c2p.mes.module.backend.controller.admin.commissionflow.vo.*;

/**
 * 轻MES-佣金流水 Mapper
 *
 * @author QQ
 */
@Mapper
public interface CommissionFlowMapper extends BaseMapperX<CommissionFlowDO> {

    default PageResult<CommissionFlowDO> selectPage(CommissionFlowPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CommissionFlowDO>()
                .eqIfPresent(CommissionFlowDO::getOrderId, reqVO.getOrderId())
                .eqIfPresent(CommissionFlowDO::getUserId, reqVO.getUserId())
                .eqIfPresent(CommissionFlowDO::getDeptId, reqVO.getDeptId())
                .eqIfPresent(CommissionFlowDO::getAmount, reqVO.getAmount())
                .eqIfPresent(CommissionFlowDO::getTaxAmount, reqVO.getTaxAmount())
                .eqIfPresent(CommissionFlowDO::getRealAmount, reqVO.getRealAmount())
                .eqIfPresent(CommissionFlowDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CommissionFlowDO::getOutTradeNo, reqVO.getOutTradeNo())
                .eqIfPresent(CommissionFlowDO::getBatchNo, reqVO.getBatchNo())
                .eqIfPresent(CommissionFlowDO::getFailReason, reqVO.getFailReason())
                .betweenIfPresent(CommissionFlowDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CommissionFlowDO::getId));
    }

    /**
     * 根据订单ID查询一条佣金流水（会员端已完成任务展示税后佣金）
     */
    default CommissionFlowDO selectOneByOrderId(Long orderId) {
        return selectOne(CommissionFlowDO::getOrderId, orderId);
    }

    /**
     * 统计已发放金额合计（状态=发放成功）
     */
    @Select("SELECT COALESCE(SUM(real_amount), 0) FROM backend_commission_flow WHERE status = #{status} AND create_time >= #{start} AND create_time < #{end}")
    BigDecimal sumRealAmountByStatusAndDateRange(@Param("status") Integer status, @Param("start") String start, @Param("end") String end);

    /**
     * 查询用户在该日期之前的累计应纳税所得额（累计税前佣金金额）
     * 用于计算累进税率
     * 优化：使用 SQL SUM 聚合函数，避免查询所有记录后在内存中累加
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM backend_commission_flow WHERE user_id = #{userId} AND create_time < #{beforeDate} AND deleted = 0")
    BigDecimal sumAmountByUserIdBeforeDate(@Param("userId") Long userId, @Param("beforeDate") java.time.LocalDateTime beforeDate);
    
    /**
     * 查询用户在该日期之前的累计应纳税所得额（累计税前佣金金额）
     * 用于计算累进税率（重载方法，接受 LocalDate 参数）
     */
    default BigDecimal sumAmountByUserIdBeforeDate(Long userId, LocalDate beforeDate) {
        if (userId == null || beforeDate == null) {
            return BigDecimal.ZERO;
        }
        return sumAmountByUserIdBeforeDate(userId, beforeDate.atStartOfDay());
    }

    /**
     * 查询用户在该日期当天的累计应纳税所得额（累计税前佣金金额）
     * 用于从年度统计表中减去当天的金额，获取该日期之前的累计收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM backend_commission_flow WHERE user_id = #{userId} AND DATE(create_time) = #{date} AND deleted = 0")
    BigDecimal sumAmountByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    /**
     * 查询该用户当前已存在的最近一条佣金流水的累计应纳税额（上一期累计应纳税额）
     * 用于计算：本期个税扣除额 = 累计应纳税额 - 上一期累计应纳税额
     */
    default BigDecimal getPreviousCumulativeTaxAmount(Long userId) {
        if (userId == null) {
            return BigDecimal.ZERO;
        }
        CommissionFlowDO prev = selectOne(new LambdaQueryWrapperX<CommissionFlowDO>()
                .eq(CommissionFlowDO::getUserId, userId)
                .orderByDesc(CommissionFlowDO::getId)
                .last("LIMIT 1"));
        if (prev == null || prev.getCumulativeTaxAmount() == null) {
            return BigDecimal.ZERO;
        }
        return prev.getCumulativeTaxAmount();
    }

}