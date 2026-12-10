package cn.studymachine.user.application;

import cn.studymachine.user.application.converter.UserConverter;
import cn.studymachine.user.application.model.CurrentUser;
import cn.studymachine.user.application.port.PasswordVerifier;
import cn.studymachine.user.application.port.UserSession;
import cn.studymachine.user.application.port.UserSession.SessionToken;
import cn.studymachine.user.domain.UserAccount;
import cn.studymachine.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 编排登录、登出和当前用户查询。 */
@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordVerifier passwordVerifier;
    private final UserSession userSession;
    private final UserConverter userConverter;

    /** 校验凭据和账号状态后建立会话，账号不存在和密码错误共用失败提示。 */
    public SessionToken login(String username, String password) {
        UserAccount user = userRepository.findByUsername(username);
        if (user == null || !passwordVerifier.matches(password, user.getPasswordHash())) {
            log.warn("登录失败: userId={} username={}", user == null ? null : user.getId(), username);
            throw new AuthFailure("用户名或密码错误");
        }
        if (!user.isEnabled()) {
            log.warn("登录失败-账号禁用: userId={} username={}", user.getId(), user.getUsername());
            throw new AuthFailure("账号已禁用");
        }

        SessionToken token = userSession.start(user.getId(), user.getUsername(), user.getRealName());
        log.info("登录成功: userId={} username={}", user.getId(), user.getUsername());
        return token;
    }

    /** 注销当前会话。 */
    public void logout() {
        userSession.logout();
    }

    /** 读取当前登录用户的可展示信息。 */
    public CurrentUser getCurrentUser() {
        Long userId = userSession.currentUserId();
        UserAccount user = userRepository.findById(userId);
        if (user == null) {
            log.warn("当前用户不存在: userId={}", userId);
            throw new AuthFailure("用户不存在");
        }
        return userConverter.toCurrentUser(user);
    }
}
