package cn.studymachine.user.infrastructure.persistence;

import cn.studymachine.user.domain.UserPermissionRepository;
import cn.studymachine.user.infrastructure.persistence.mapper.SysRoleMapper;
import cn.studymachine.user.infrastructure.persistence.mapper.SysRolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 通过既有 SQL 读取有效角色和权限，统一处理无数据的结果。 */
@Repository
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class MybatisUserPermissionRepository implements UserPermissionRepository {

    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;

    @Override
    public List<String> findRoleNames(Long userId) {
        List<String> roles = sysRoleMapper.selectRoleNamesByUserId(userId);
        return roles == null ? List.of() : roles;
    }

    @Override
    public List<String> findPermissions(Long userId) {
        List<String> permissions = sysRolePermissionMapper.selectPermissionsByUserId(userId);
        return permissions == null ? List.of() : permissions;
    }
}
