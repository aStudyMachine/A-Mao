package cn.studymachine.user.application;

import java.io.Serial;

/** 登录或当前用户查询可预期的业务拒绝。 */
public final class AuthFailure extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    AuthFailure(String message) {
        super(message);
    }
}
