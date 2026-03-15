package cn.c2p.mes.module.mes.service.routeprocedure;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.routeprocedure.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.routeprocedure.RouteProcedureDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.routeprocedure.RouteProcedureMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 工艺路线-工序关联（有序） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class RouteProcedureServiceImpl implements RouteProcedureService {

    @Resource
    private RouteProcedureMapper routeProcedureMapper;

    @Override
    public Long createRouteProcedure(RouteProcedureSaveReqVO createReqVO) {
        // 插入
        RouteProcedureDO routeProcedure = BeanUtils.toBean(createReqVO, RouteProcedureDO.class);
        routeProcedureMapper.insert(routeProcedure);
        // 返回
        return routeProcedure.getId();
    }

    @Override
    public void updateRouteProcedure(RouteProcedureSaveReqVO updateReqVO) {
        // 校验存在
        validateRouteProcedureExists(updateReqVO.getId());
        // 更新
        RouteProcedureDO updateObj = BeanUtils.toBean(updateReqVO, RouteProcedureDO.class);
        routeProcedureMapper.updateById(updateObj);
    }

    @Override
    public void deleteRouteProcedure(Long id) {
        // 校验存在
        validateRouteProcedureExists(id);
        // 删除
        routeProcedureMapper.deleteById(id);
    }

    private void validateRouteProcedureExists(Long id) {
        if (routeProcedureMapper.selectById(id) == null) {
            throw exception(ROUTE_PROCEDURE_NOT_EXISTS);
        }
    }

    @Override
    public RouteProcedureDO getRouteProcedure(Long id) {
        return routeProcedureMapper.selectById(id);
    }

    @Override
    public PageResult<RouteProcedureDO> getRouteProcedurePage(RouteProcedurePageReqVO pageReqVO) {
        return routeProcedureMapper.selectPage(pageReqVO);
    }

}