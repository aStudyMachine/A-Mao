package cn.studymachine.user.application.port;

import lombok.ToString;
import lombok.Value;

/** 登录用例所需的会话操作。 */
public interface UserSession {

    SessionToken start(Long userId, String username, String realName);

    Long currentUserId();

    void logout();

    /** HTTP 响应需要的令牌信息，令牌值禁止写入日志。 */
    @Value
    @ToString(onlyExplicitlyIncluded = true)
    class SessionToken {
        @ToString.Include
        String tokenName;
        String tokenValue;
    }
}
