package cn.studymachine.user.adapter.security;

import cn.dev33.satoken.stp.StpInterface;
import cn.studymachine.user.application.UserPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/** 适配 Sa-Token 的本机授权查询，按需读取角色或权限。 */
@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class StpInterfaceImpl implements StpInterface {

    private final UserPermissionService userPermissionService;

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.valueOf(String.valueOf(loginId));
        return userPermissionService.listRoleNames(userId);
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = Long.valueOf(String.valueOf(loginId));
        return userPermissionService.listPermissions(userId);
    }
}
