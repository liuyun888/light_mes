package cn.c2p.mes.module.backend.service.displaycolumns;

import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsPageReqVO;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsRespVO;
import cn.c2p.mes.module.backend.controller.admin.displaycolumns.vo.DisplayColumnsSaveReqVO;
import cn.c2p.mes.module.backend.dal.dataobject.displaycolumns.DisplayColumnsDO;
import jakarta.validation.Valid;

/**
 * 用户显示列设置 Service 接口
 *
 * @author ZYQ
 */
public interface DisplayColumnsService {

    /**
     * 创建用户显示列设置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDisplayColumns(@Valid DisplayColumnsSaveReqVO createReqVO);

    /**
     * 更新用户显示列设置
     *
     * @param updateReqVO 更新信息
     */
    void updateDisplayColumns(@Valid DisplayColumnsSaveReqVO updateReqVO);

    /**
     * 删除用户显示列设置
     *
     * @param id 编号
     */
    void deleteDisplayColumns(Long id);

    /**
     * 获得用户显示列设置
     *
     * @param id 编号
     * @return 用户显示列设置
     */
    DisplayColumnsDO getDisplayColumns(Long id);

    /**
     * 获得用户显示列设置分页
     *
     * @param pageReqVO 分页查询
     * @return 用户显示列设置分页
     */
    PageResult<DisplayColumnsDO> getDisplayColumnsPage(DisplayColumnsPageReqVO pageReqVO);

    /**
     * 保存用户显示列设置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    void saveDisplayColumns(DisplayColumnsSaveReqVO createReqVO);

    /**
     * 获取用户显示列设置
     * @param apiKey
     * @return
     */
    DisplayColumnsRespVO getDisplayColumnsByKey(String apiKey);
}