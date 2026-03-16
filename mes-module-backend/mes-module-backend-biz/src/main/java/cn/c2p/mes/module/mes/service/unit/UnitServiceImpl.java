package cn.c2p.mes.module.mes.service.unit;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import java.util.List;

import cn.c2p.mes.module.mes.controller.admin.unit.vo.UnitPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.unit.vo.UnitSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.unit.UnitMapper;
import cn.c2p.mes.module.mes.dal.mysql.product.ProductMapper;
import cn.c2p.mes.module.mes.dal.dataobject.product.ProductDO;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 计量单位 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class UnitServiceImpl implements UnitService {

    @Resource
    private UnitMapper unitMapper;

    @Resource
    private ProductMapper productMapper;

    @Override
    public Long createUnit(UnitSaveReqVO createReqVO) {
        // 1. 唯一性校验（同租户内 name 唯一）
        validateUnitNameUnique(null, createReqVO.getName());
        // 2. 插入
        UnitDO unit = BeanUtils.toBean(createReqVO, UnitDO.class);
        unitMapper.insert(unit);
        // 返回
        return unit.getId();
    }

    @Override
    public void updateUnit(UnitSaveReqVO updateReqVO) {
        // 校验存在
        validateUnitExists(updateReqVO.getId());
        // 名称唯一校验（排除自身）
        validateUnitNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 更新
        UnitDO updateObj = BeanUtils.toBean(updateReqVO, UnitDO.class);
        unitMapper.updateById(updateObj);
    }

    @Override
    public void deleteUnit(Long id) {
        // 校验存在
        validateUnitExists(id);
        // 被产品引用检查
        Long useCount = productMapper.selectCount(
                new LambdaQueryWrapperX<ProductDO>()
                        .eq(ProductDO::getUnitId, id)
        );
        if (useCount != null && useCount > 0) {
            throw exception(UNIT_IN_USE);
        }
        // 逻辑删除（BaseDO + 逻辑删除注解自动处理 deleted 字段）
        unitMapper.deleteById(id);
    }

    private void validateUnitExists(Long id) {
        if (unitMapper.selectById(id) == null) {
            throw exception(UNIT_NOT_EXISTS);
        }
    }

    private void validateUnitNameUnique(Long id, String name) {
        if (name == null) {
            return;
        }
        UnitDO exist = unitMapper.selectOne(
                new LambdaQueryWrapperX<UnitDO>()
                        .eq(UnitDO::getName, name)
                        .neIfPresent(UnitDO::getId, id)
        );
        if (exist != null) {
            throw exception(UNIT_NAME_DUPLICATE);
        }
    }

    @Override
    public UnitDO getUnit(Long id) {
        return unitMapper.selectById(id);
    }

    @Override
    public PageResult<UnitDO> getUnitPage(UnitPageReqVO pageReqVO) {
        return unitMapper.selectPage(pageReqVO);
    }

    @Override
    public List<UnitDO> getUnitList() {
        return unitMapper.selectList();
    }

}