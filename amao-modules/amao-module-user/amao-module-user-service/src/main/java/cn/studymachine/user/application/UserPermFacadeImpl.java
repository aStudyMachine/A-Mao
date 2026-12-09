package cn.studymachine.user.application;

import cn.studymachine.user.api.UserPermFacade;
import cn.studymachine.user.api.dto.UserPermDTO;
import cn.studymachine.user.domain.UserPermissionRepository;
import cn.studymachine.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 查询用户的有效授权，供内部 RPC 和本机鉴权使用。 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserPermFacadeImpl implements UserPermFacade {

    private final UserRepository userRepository;
    private final UserPermissionRepository permissionRepository;

    @Override
    public UserPermDTO getUserPerm(Long userId) {
        if (userId == null || userRepository.findById(userId) == null) {
            return null;
        }
        UserPermDTO dto = new UserPermDTO();
        dto.setUserId(userId);
        dto.setRoles(listRoleNames(userId));
        dto.setPermissions(listPermissions(userId));
        return dto;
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
