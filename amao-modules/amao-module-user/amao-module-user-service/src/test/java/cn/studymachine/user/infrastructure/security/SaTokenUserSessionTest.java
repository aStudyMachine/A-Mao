package cn.studymachine.user.infrastructure.security;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.studymachine.user.application.port.UserSession.SessionToken;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

/** 核对会话适配器保留已有会话属性和令牌字段。 */
class SaTokenUserSessionTest {

    @Test
    void startKeepsSessionFields() {
        try (MockedStatic<StpUtil> stp = mockStatic(StpUtil.class)) {
            SaSession initialSession = mock(SaSession.class);
            SaSession reloadedSession = mock(SaSession.class);
            stp.when(StpUtil::getSession).thenReturn(initialSession, reloadedSession);
            stp.when(StpUtil::getTokenName).thenReturn("Authorization");
            stp.when(StpUtil::getTokenValue).thenReturn("tok-1");

            SessionToken token = new SaTokenUserSession().start(1L, "admin", "超管");

            assertEquals(new SessionToken("Authorization", "tok-1"), token);
            stp.verify(() -> StpUtil.login(1L));
            verify(initialSession).set("username", "admin");
            verify(reloadedSession).set("realName", "超管");
        }
    }
}
