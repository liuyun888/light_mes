package cn.c2p.mes.module.mes.service.defectitem;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.c2p.mes.module.mes.controller.admin.defectitem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.defectitem.DefectItemDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.dal.mysql.defectitem.DefectItemMapper;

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

    @Override
    public Long createDefectItem(DefectItemSaveReqVO createReqVO) {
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
        // 更新
        DefectItemDO updateObj = BeanUtils.toBean(updateReqVO, DefectItemDO.class);
        defectItemMapper.updateById(updateObj);
    }

    @Override
    public void deleteDefectItem(Long id) {
        // 校验存在
        validateDefectItemExists(id);
        // 删除
        defectItemMapper.deleteById(id);
    }

    private void validateDefectItemExists(Long id) {
        if (defectItemMapper.selectById(id) == null) {
            throw exception(DEFECT_ITEM_NOT_EXISTS);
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

}