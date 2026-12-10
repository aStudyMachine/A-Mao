package cn.studymachine.user.application;

import cn.studymachine.user.application.converter.UserConverter;
import cn.studymachine.user.application.model.CurrentUser;
import cn.studymachine.user.application.port.PasswordVerifier;
import cn.studymachine.user.application.port.UserSession;
import cn.studymachine.user.application.port.UserSession.SessionToken;
import cn.studymachine.user.domain.UserAccount;
import cn.studymachine.user.domain.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** 在端口处隔离密码算法和会话框架，验证登录与当前用户查询。 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordVerifier passwordVerifier;
    @Mock
    private UserSession userSession;
    @Spy
    private UserConverter userConverter = Mappers.getMapper(UserConverter.class);
    @InjectMocks
    private AuthService authService;

    @Test
    void login_userNotFound() {
        AuthFailure failure = assertThrows(AuthFailure.class, () -> authService.login("ghost", "123456"));

        assertEquals("用户名或密码错误", failure.getMessage());
        verifyNoInteractions(passwordVerifier, userSession);
    }

    @Test
    void login_wrongPassword() {
        when(userRepository.findByUsername("admin")).thenReturn(account(1));

        AuthFailure failure = assertThrows(AuthFailure.class, () -> authService.login("admin", "bad"));

        assertEquals("用户名或密码错误", failure.getMessage());
        verifyNoInteractions(userSession);
    }

    @Test
    void login_disabled() {
        when(userRepository.findByUsername("admin")).thenReturn(account(0));
        when(passwordVerifier.matches("123456", "hash")).thenReturn(true);

        AuthFailure failure = assertThrows(AuthFailure.class, () -> authService.login("admin", "123456"));

        assertEquals("账号已禁用", failure.getMessage());
        verifyNoInteractions(userSession);
    }

    @Test
    void login_success() {
        when(userRepository.findByUsername("admin")).thenReturn(account(1));
        when(passwordVerifier.matches("123456", "hash")).thenReturn(true);
        when(userSession.start(1L, "admin", "超管")).thenReturn(new SessionToken("Authorization", "tok-1"));

        SessionToken token = authService.login("admin", "123456");

        assertEquals(new SessionToken("Authorization", "tok-1"), token);
    }

    @Test
    void getCurrentUser_mapsAccountToSummary() {
        when(userSession.currentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(account(1));

        assertEquals(new CurrentUser(1L, "admin", "超管"), authService.getCurrentUser());
    }

    @Test
    void getCurrentUser_userNotFound() {
        when(userSession.currentUserId()).thenReturn(1L);

        AuthFailure failure = assertThrows(AuthFailure.class, authService::getCurrentUser);

        assertEquals("用户不存在", failure.getMessage());
    }

    private UserAccount account(Integer status) {
        return new UserAccount(1L, "admin", "超管", "hash", status);
    }
}
