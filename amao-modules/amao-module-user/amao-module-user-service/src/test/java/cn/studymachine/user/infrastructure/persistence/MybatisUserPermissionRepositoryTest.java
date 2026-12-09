package cn.studymachine.user.infrastructure.persistence;

import cn.studymachine.user.infrastructure.persistence.mapper.SysRoleMapper;
import cn.studymachine.user.infrastructure.persistence.mapper.SysRolePermissionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * 用户授权仓储透传查询结果，并将无数据规范为空列表。
 */
@ExtendWith(MockitoExtension.class)
class MybatisUserPermissionRepositoryTest {

    @Mock
    private SysRoleMapper sysRoleMapper;

    @Mock
    private SysRolePermissionMapper sysRolePermissionMapper;

    @InjectMocks
    private MybatisUserPermissionRepository repository;

    @Test
    void findRoleNamesReturnsMapperResults() {
        when(sysRoleMapper.selectRoleNamesByUserId(1L)).thenReturn(List.of("admin", "ops"));
        assertEquals(List.of("admin", "ops"), repository.findRoleNames(1L));
    }

    @Test
    void findPermissionsReturnsEmptyListForNull() {
        when(sysRolePermissionMapper.selectPermissionsByUserId(1L)).thenReturn(null);
        assertTrue(repository.findPermissions(1L).isEmpty());
    }

    @Test
    void findPermissionsReturnsMapperResults() {
        when(sysRolePermissionMapper.selectPermissionsByUserId(1L))
                .thenReturn(List.of("sys:dict:list"));
        assertEquals(List.of("sys:dict:list"), repository.findPermissions(1L));
    }
}
