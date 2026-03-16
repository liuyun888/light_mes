package cn.c2p.mes.module.mes.service.unit;

import java.util.List;

import jakarta.validation.Valid;
import cn.c2p.mes.module.mes.controller.admin.unit.vo.UnitPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.unit.vo.UnitSaveReqVO;
import cn.c2p.mes.module.mes.dal.dataobject.unit.UnitDO;
import cn.c2p.mes.framework.common.pojo.PageResult;

/**
 * 计量单位 Service 接口
 *
 * @author QQ
 */
public interface UnitService {

    /**
     * 创建计量单位
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createUnit(@Valid UnitSaveReqVO createReqVO);

    /**
     * 更新计量单位
     *
     * @param updateReqVO 更新信息
     */
    void updateUnit(@Valid UnitSaveReqVO updateReqVO);

    /**
     * 删除计量单位
     *
     * @param id 编号
     */
    void deleteUnit(Long id);

    /**
     * 获得计量单位
     *
     * @param id 编号
     * @return 计量单位
     */
    UnitDO getUnit(Long id);

    /**
     * 获得计量单位分页
     *
     * @param pageReqVO 分页查询
     * @return 计量单位分页
     */
    PageResult<UnitDO> getUnitPage(UnitPageReqVO pageReqVO);

    /**
     * 获得全部计量单位列表（下拉使用）
     *
     * @return 计量单位列表
     */
    List<UnitDO> getUnitList();

}