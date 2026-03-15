package cn.c2p.mes.module.mes.service.route;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.mes.controller.admin.route.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.route.RouteDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * 工艺路线 Service 接口
 *
 * @author QQ
 */
public interface RouteService {

    /**
     * 创建工艺路线
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRoute(@Valid RouteSaveReqVO createReqVO);

    /**
     * 更新工艺路线
     *
     * @param updateReqVO 更新信息
     */
    void updateRoute(@Valid RouteSaveReqVO updateReqVO);

    /**
     * 删除工艺路线
     *
     * @param id 编号
     */
    void deleteRoute(Long id);

    /**
     * 获得工艺路线
     *
     * @param id 编号
     * @return 工艺路线
     */
    RouteDO getRoute(Long id);

    /**
     * 获得工艺路线分页
     *
     * @param pageReqVO 分页查询
     * @return 工艺路线分页
     */
    PageResult<RouteDO> getRoutePage(RoutePageReqVO pageReqVO);

}