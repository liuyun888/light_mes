package cn.c2p.mes.module.mes.dal.mysql.record;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.record.RecordDO;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;
import cn.c2p.mes.module.mes.controller.admin.record.vo.*;

import java.util.List;

/**
 * 报工记录 Mapper
 *
 * @author QQ
 */
@Mapper
public interface RecordMapper extends BaseMapperX<RecordDO> {

    default long selectCountByTaskId(Long taskId) {
        return selectCount(new LambdaQueryWrapperX<RecordDO>()
                .eq(RecordDO::getTaskId, taskId));
    }

    default List<RecordDO> selectRecentByTaskAndUser(Long taskId, Long userId, int limit) {
        int lim = Math.max(1, Math.min(limit, 20));
        return selectList(new LambdaQueryWrapperX<RecordDO>()
                .eq(RecordDO::getTaskId, taskId)
                .eq(RecordDO::getUserId, userId)
                .orderByDesc(RecordDO::getCreateTime)
                .last("LIMIT " + lim));
    }

    @Select("SELECT COUNT(1) FROM mes_record WHERE work_order_id = #{workOrderId} AND status = 1 AND deleted = 0")
    Long selectApprovedCountByWorkOrderId(@Param("workOrderId") Long workOrderId);

    default PageResult<RecordDO> selectPage(RecordPageReqVO reqVO) {
        LambdaQueryWrapper<RecordDO> w = new LambdaQueryWrapperX<RecordDO>()
                .eqIfPresent(RecordDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(RecordDO::getWorkOrderId, reqVO.getWorkOrderId())
                .eqIfPresent(RecordDO::getProcedureId, reqVO.getProcedureId())
                .likeIfPresent(RecordDO::getProcedureName, reqVO.getProcedureName())
                .eqIfPresent(RecordDO::getUserId, reqVO.getUserId())
                .likeIfPresent(RecordDO::getUserName, reqVO.getUserName())
                .eqIfPresent(RecordDO::getPricingType, reqVO.getPricingType())
                .eqIfPresent(RecordDO::getReportQty, reqVO.getReportQty())
                .eqIfPresent(RecordDO::getGoodQty, reqVO.getGoodQty())
                .eqIfPresent(RecordDO::getDefectQty, reqVO.getDefectQty())
                .eqIfPresent(RecordDO::getDefectDetail, reqVO.getDefectDetail())
                .betweenIfPresent(RecordDO::getStartTime, reqVO.getStartTime())
                .betweenIfPresent(RecordDO::getEndTime, reqVO.getEndTime())
                .eqIfPresent(RecordDO::getWorkMinutes, reqVO.getWorkMinutes())
                .eqIfPresent(RecordDO::getWageAmount, reqVO.getWageAmount())
                .eqIfPresent(RecordDO::getPhotos, reqVO.getPhotos())
                .eqIfPresent(RecordDO::getCollectData, reqVO.getCollectData())
                .eqIfPresent(RecordDO::getCustomFields, reqVO.getCustomFields())
                .eqIfPresent(RecordDO::getStatus, reqVO.getStatus())
                .eqIfPresent(RecordDO::getApproveUserId, reqVO.getApproveUserId())
                .betweenIfPresent(RecordDO::getApproveTime, reqVO.getApproveTime())
                .eqIfPresent(RecordDO::getApproveRemark, reqVO.getApproveRemark())
                .eqIfPresent(RecordDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(RecordDO::getCreateTime, reqVO.getCreateTime());

        if (StrUtil.isNotBlank(reqVO.getWorkOrderNo())) {
            w = w.apply("EXISTS (SELECT 1 FROM mes_work_order o WHERE o.id = mes_record.work_order_id AND o.deleted = 0 AND o.order_no LIKE CONCAT('%',{0},'%'))",
                    reqVO.getWorkOrderNo());
        }

        w.orderByDesc(RecordDO::getCreateTime);
        return selectPage(reqVO, w);
    }

}
