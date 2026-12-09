package cn.studymachine.user.infrastructure.security;

import cn.dev33.satoken.stp.StpUtil;
import cn.studymachine.user.application.port.UserSession;
import org.springframework.stereotype.Component;

/** 使用现有 Sa-Token 会话及属性名保存登录信息。 */
@Component
public class SaTokenUserSession implements UserSession {

    @Override
    public SessionToken start(Long userId, String username, String realName) {
        StpUtil.login(userId);
        // 每次写入前重新加载会话，缩短并发终端变更被覆盖的时间窗口。
        StpUtil.getSession().set("username", username);
        StpUtil.getSession().set("realName", realName);
        return new SessionToken(StpUtil.getTokenName(), StpUtil.getTokenValue());
    }

    @Override
    public Long currentUserId() {
        return Long.valueOf(String.valueOf(StpUtil.getLoginId()));
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }
}
