package cn.c2p.mes.module.mes.service.columnconfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.mes.controller.admin.columnconfig.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.columnconfig.ColumnConfigDO;
import cn.c2p.mes.module.mes.dal.mysql.columnconfig.ColumnConfigMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.COLUMN_CONFIG_NOT_EXISTS;

/**
 * 列配置（用户级别） Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
public class ColumnConfigServiceImpl implements ColumnConfigService {

    @Resource
    private ColumnConfigMapper columnConfigMapper;

    @Override
    public Long createColumnConfig(ColumnConfigSaveReqVO createReqVO) {
        // 插入
        ColumnConfigDO columnConfig = BeanUtils.toBean(createReqVO, ColumnConfigDO.class);
        columnConfigMapper.insert(columnConfig);
        // 返回
        return columnConfig.getId();
    }

    @Override
    public void updateColumnConfig(ColumnConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateColumnConfigExists(updateReqVO.getId());
        // 更新
        ColumnConfigDO updateObj = BeanUtils.toBean(updateReqVO, ColumnConfigDO.class);
        columnConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteColumnConfig(Long id) {
        // 校验存在
        validateColumnConfigExists(id);
        // 删除
        columnConfigMapper.deleteById(id);
    }

    private void validateColumnConfigExists(Long id) {
        if (columnConfigMapper.selectById(id) == null) {
            throw exception(COLUMN_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public ColumnConfigDO getColumnConfig(Long id) {
        return columnConfigMapper.selectById(id);
    }

    @Override
    public PageResult<ColumnConfigDO> getColumnConfigPage(ColumnConfigPageReqVO pageReqVO) {
        return columnConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public ColumnConfigDO getColumnConfig(Long userId, String pageCode) {
        return columnConfigMapper.selectByUserAndPage(userId, pageCode);
    }

    @Override
    public void saveColumnConfig(ColumnConfigSaveReqVO saveReqVO) {
        ColumnConfigDO exist = columnConfigMapper.selectByUserAndPage(saveReqVO.getUserId(), saveReqVO.getPageCode());
        ColumnConfigDO toSave = BeanUtils.toBean(saveReqVO, ColumnConfigDO.class);
        if (exist == null) {
            columnConfigMapper.insert(toSave);
        } else {
            toSave.setId(exist.getId());
            columnConfigMapper.updateById(toSave);
        }
    }

}