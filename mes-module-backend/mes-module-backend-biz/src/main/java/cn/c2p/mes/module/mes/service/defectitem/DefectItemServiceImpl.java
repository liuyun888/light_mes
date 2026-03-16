package cn.c2p.mes.module.mes.service.defectitem;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import java.util.List;

import cn.c2p.mes.module.mes.controller.admin.defectitem.vo.DefectItemPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.defectitem.vo.DefectItemSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.defectitem.DefectItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.defectitem.DefectItemMapper;
import cn.c2p.mes.module.mes.dal.mysql.procedure.ProcedureMapper;
import cn.c2p.mes.module.mes.dal.dataobject.procedure.ProcedureDO;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;

/**
 * 不良品项 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class DefectItemServiceImpl implements DefectItemService {

    @Resource
    private DefectItemMapper defectItemMapper;

    @Resource
    private ProcedureMapper procedureMapper;

    @Override
    public Long createDefectItem(DefectItemSaveReqVO createReqVO) {
        // 名称唯一校验
        validateNameUnique(null, createReqVO.getName());
        // 插入
        DefectItemDO defectItem = BeanUtils.toBean(createReqVO, DefectItemDO.class);
        defectItemMapper.insert(defectItem);
        // 返回
        return defectItem.getId();
    }

    @Override
    public void updateDefectItem(DefectItemSaveReqVO updateReqVO) {
        // 校验存在
        validateDefectItemExists(updateReqVO.getId());
        // 名称唯一（排除自身）
        validateNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 更新
        DefectItemDO updateObj = BeanUtils.toBean(updateReqVO, DefectItemDO.class);
        defectItemMapper.updateById(updateObj);
    }

    @Override
    public void deleteDefectItem(Long id) {
        // 校验存在
        validateDefectItemExists(id);
        // 工序引用检查：JSON_CONTAINS(defect_item_ids, JSON_ARRAY(id))
        Long count = procedureMapper.selectCount(
                new LambdaQueryWrapperX<ProcedureDO>()
                        .apply("JSON_CONTAINS(defect_item_ids, JSON_ARRAY({0}))", id)
        );
        if (count != null && count > 0) {
            throw exception(DEFECT_ITEM_IN_USE);
        }
        // 逻辑删除
        defectItemMapper.deleteById(id);
    }

    private void validateDefectItemExists(Long id) {
        if (defectItemMapper.selectById(id) == null) {
            throw exception(DEFECT_ITEM_NOT_EXISTS);
        }
    }

    private void validateNameUnique(Long id, String name) {
        if (name == null) {
            return;
        }
        DefectItemDO exist = defectItemMapper.selectOne(
                new LambdaQueryWrapperX<DefectItemDO>()
                        .eq(DefectItemDO::getName, name)
                        .neIfPresent(DefectItemDO::getId, id)
        );
        if (exist != null) {
            // 复用 NOT_EXISTS 不合适，这里直接抛通用错误码或可新增 DEFECT_ITEM_NAME_DUPLICATE（如需更细）
            throw exception(DEFECT_ITEM_IN_USE); // 简化：沿用 IN_USE 提示，实际项目中可再细分
        }
    }

    @Override
    public DefectItemDO getDefectItem(Long id) {
        return defectItemMapper.selectById(id);
    }

    @Override
    public PageResult<DefectItemDO> getDefectItemPage(DefectItemPageReqVO pageReqVO) {
        return defectItemMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DefectItemDO> getDefectItemList() {
        return defectItemMapper.selectList();
    }

}