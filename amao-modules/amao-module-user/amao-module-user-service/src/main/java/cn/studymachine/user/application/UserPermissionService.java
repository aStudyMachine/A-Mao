package cn.studymachine.user.application;

import cn.studymachine.user.application.model.UserPermissions;
import cn.studymachine.user.domain.UserPermissionRepository;
import cn.studymachine.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 查询用户的有效授权，供内部 RPC 和本机鉴权使用。 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserPermissionService {

    private final UserRepository userRepository;
    private final UserPermissionRepository permissionRepository;

    /** 按用户主键查询授权，主键为空或账号不存在时返回 null。 */
    public UserPermissions getUserPerm(Long userId) {
        if (userId == null || userRepository.findById(userId) == null) {
            return null;
        }
        return new UserPermissions(userId, listRoleNames(userId), listPermissions(userId));
    }

    /** 读取角色标识，供本机鉴权按需使用。 */
    public List<String> listRoleNames(Long userId) {
        return permissionRepository.findRoleNames(userId);
    }

    /** 读取权限标识，供本机鉴权按需使用。 */
    public List<String> listPermissions(Long userId) {
        return permissionRepository.findPermissions(userId);
    }
}
