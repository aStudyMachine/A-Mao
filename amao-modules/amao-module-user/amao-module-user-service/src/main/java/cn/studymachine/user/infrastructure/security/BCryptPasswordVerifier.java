package cn.studymachine.user.infrastructure.security;

import cn.hutool.v7.crypto.digest.BCrypt;
import cn.studymachine.user.application.port.PasswordVerifier;
import org.springframework.stereotype.Component;

/** 使用既有 BCrypt 算法校验用户密码。 */
@Component
public class BCryptPasswordVerifier implements PasswordVerifier {

    @Override
    public boolean matches(String password, String passwordHash) {
        return BCrypt.checkpw(password, passwordHash);
    }
}
