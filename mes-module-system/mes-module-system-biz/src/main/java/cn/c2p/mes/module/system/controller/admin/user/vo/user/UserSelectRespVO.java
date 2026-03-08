package cn.c2p.mes.module.system.controller.admin.user.vo.user;

import lombok.Data;

@Data
public class UserSelectRespVO {

    private Long id;

    private String username;

    private String nickname;

    private String realName;

    private String deptName;

    private String roleName;
}
