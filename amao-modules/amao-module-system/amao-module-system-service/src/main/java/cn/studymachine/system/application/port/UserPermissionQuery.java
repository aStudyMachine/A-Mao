package cn.studymachine.system.application.port;

import cn.studymachine.system.application.model.UserPermissions;

/** 系统域读取鉴权所需角色与权限的出站端口。 */
public interface UserPermissionQuery {

    /** 查询指定用户的授权。查询失败或没有数据时，返回空角色与空权限。 */
    UserPermissions getUserPerm(Long userId);
}
