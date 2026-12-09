package cn.studymachine.user.application.model;

import lombok.Value;

import java.util.List;

/** 用户域应用层查询到的有效授权。 */
@Value
public class UserPermissions {

    /** 用户主键（t_sys_user.id） */
    private Long userId;

    /** 角色标识列表（t_sys_role.role_name，已去重；无角色时为空列表） */
    private List<String> roles;

    /** 权限标识列表（t_sys_role_permission.permission，已去重；无权限时为空列表） */
    private List<String> permissions;
}
