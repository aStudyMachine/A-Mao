package cn.studymachine.system.adapter.security;

import cn.studymachine.system.application.model.UserPermissions;
import cn.studymachine.system.application.port.UserPermissionQuery;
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
 * 系统域 Sa-Token 适配器读取角色和权限，并处理缺失结果和查询异常。
 */
@ExtendWith(MockitoExtension.class)
class StpInterfaceImplTest {

    @Mock
    private UserPermissionQuery userPermissionQuery;

    @InjectMocks
    private StpInterfaceImpl stpInterface;

    @Test
    void readsRolesAndPermissions() {
        UserPermissions permissions = new UserPermissions();
        permissions.setRoles(List.of("admin"));
        permissions.setPermissions(List.of("sys:dict:list"));
        when(userPermissionQuery.getUserPerm(1L)).thenReturn(permissions);

        assertEquals(List.of("admin"), stpInterface.getRoleList(1L, "login"));
        assertEquals(List.of("sys:dict:list"), stpInterface.getPermissionList(1L, "login"));
    }

    @Test
    void missingResultReturnsEmptyLists() {
        when(userPermissionQuery.getUserPerm(1L)).thenReturn(null);
        assertTrue(stpInterface.getRoleList(1L, "login").isEmpty());
        assertTrue(stpInterface.getPermissionList(1L, "login").isEmpty());
    }

    @Test
    void queryErrorReturnsEmptyLists() {
        when(userPermissionQuery.getUserPerm(1L)).thenThrow(new RuntimeException("rpc down"));
        assertTrue(stpInterface.getRoleList(1L, "login").isEmpty());
        assertTrue(stpInterface.getPermissionList(1L, "login").isEmpty());
    }
}
