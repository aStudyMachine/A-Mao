package cn.studymachine.system.application.model;

import lombok.Data;

import java.util.List;

/** 系统域鉴权使用的角色和权限标识。 */
@Data
public class UserPermissions {

    /** 角色标识列表。 */
    private List<String> roles = List.of();

    /** 权限标识列表。 */
    private List<String> permissions = List.of();
}
