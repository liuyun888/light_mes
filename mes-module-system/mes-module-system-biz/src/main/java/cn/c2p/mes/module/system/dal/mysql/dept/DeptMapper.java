package cn.c2p.mes.module.system.dal.mysql.dept;

import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.framework.mybatis.core.query.QueryWrapperX;
import cn.c2p.mes.module.system.controller.admin.dept.vo.dept.DeptListReqVO;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

@Mapper
public interface DeptMapper extends BaseMapperX<DeptDO> {

    default List<DeptDO> selectList(DeptListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<DeptDO>()
                .likeIfPresent(DeptDO::getName, reqVO.getName())
                .likeIfPresent(DeptDO::getOrgShortname, reqVO.getOrgShortName())
                .eqIfPresent(DeptDO::getStatus, reqVO.getStatus())
                .eq(reqVO.getOrgDeptFlag() != null, DeptDO::getOrgDeptFlag, reqVO.getOrgDeptFlag())
                .eq(reqVO.getParentOrgId() != null, DeptDO::getParentOrgId, reqVO.getParentOrgId())
                .inIfPresent(DeptDO::getId,reqVO.getDeptIdList()
        ));
    }

    default DeptDO selectByParentIdAndName(Long parentId, String name) {
        QueryWrapperX<DeptDO> queryWrapperX = new QueryWrapperX<>();
        queryWrapperX.eq("parent_id", parentId);
        queryWrapperX.eq("org_shortname", name);
        queryWrapperX.last("limit 1");

        return selectOne(queryWrapperX);
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(DeptDO::getParentId, parentId);
    }

    default List<DeptDO> selectListByParentId(Collection<Long> parentIds) {
        QueryWrapperX<DeptDO> queryWrapperX = new QueryWrapperX<>();
        queryWrapperX.in("parent_id", parentIds);
        queryWrapperX.eq("org_dept_flag", 0);

        return selectList(queryWrapperX);
    }

    /**
     * 查询部门下的子部门
     * @param parentIds
     * @return
     */
    default List<DeptDO> selectDeptListByParentId(Collection<Long> parentIds) {
        QueryWrapperX<DeptDO> queryWrapperX = new QueryWrapperX<>();
        queryWrapperX.in("parent_id", parentIds);
        queryWrapperX.eq("org_dept_flag", 1);

        return selectList(queryWrapperX);
    }

    /**
     * 根据机构id查询机构下的部门
     * @param institutionList
     * @return
     */
    /*default List<DeptDO> selectInstitutionDeptListByInstitutionId(Collection<Long> institutionList) {
        QueryWrapperX<DeptDO> queryWrapperX = new QueryWrapperX<>();
        queryWrapperX.in("parent_org_id", institutionList);
        queryWrapperX.eq("org_dept_flag", 1);
        queryWrapperX.eq("deleted", false);
        return selectList(queryWrapperX);
    }*/

    default List<DeptDO> selectListByLeaderUserId(Long id) {
        return selectList(DeptDO::getLeaderUserId, id);
    }

    default DeptDO selectByNameAndOrgCode(@Param("name") String name, @Param("orgCode") String orgCode, @Param("flag") Integer flag) {

        QueryWrapperX<DeptDO> queryWrapperX = new QueryWrapperX<>();
        queryWrapperX.eq("org_dept_flag", flag);
        queryWrapperX.and(wrapper -> wrapper.eq("name", name).or().eq("org_code", orgCode));

        queryWrapperX.last("limit 1");

        return selectOne(queryWrapperX);
    }

    default DeptDO selectByNameAndOrgCodeAndId(@Param("name") String name, @Param("orgCode") String orgCode, @Param("id") Long id, @Param("flag") Integer flag) {

        QueryWrapperX<DeptDO> queryWrapperX = new QueryWrapperX<>();
        queryWrapperX.ne("id", id);
        queryWrapperX.eq("org_dept_flag", flag);
        queryWrapperX.and(wrapper -> wrapper.eq("org_shortname", name).or().eq("org_code", orgCode));
        queryWrapperX.last("limit 1");

        return selectOne(queryWrapperX);
    }

    /**
     * 获取指定父机构下的启用状态的子机构数量
     *
     * @param parentId 父机构编号
     * @param status   状态
     * @return 子机构数量
     */
    @Select("SELECT COUNT(*) FROM system_dept WHERE parent_id = #{parentId} AND status = #{status} AND deleted = FALSE")
    Integer selectCountByParentIdAndStatus(@Param("parentId") Long parentId, @Param("status") Integer status);

    @Select("""
    SELECT org_shortname
    FROM system_dept
    WHERE url LIKE #{url}
      AND status = 0
      AND deleted = FALSE
    ORDER BY 
      (LENGTH(org_path) - LENGTH(REPLACE(org_path, '/', ''))) ASC
    LIMIT 1
    """)
    String getDeptName(@Param("url") String url);

}
