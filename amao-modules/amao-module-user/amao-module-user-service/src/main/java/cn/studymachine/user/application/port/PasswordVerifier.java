package cn.studymachine.user.application.port;

/** 校验明文密码与已保存的密码哈希。 */
public interface PasswordVerifier {

    boolean matches(String password, String passwordHash);
}
