package cn.studymachine.user.adapter.web;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.application.AuthFailure;
import cn.studymachine.user.application.AuthService;
import cn.studymachine.user.web.api.AuthWebApi;
import cn.studymachine.user.web.api.dto.LoginReqDTO;
import cn.studymachine.user.web.api.dto.LoginRespDTO;
import cn.studymachine.user.web.api.dto.UserInfoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

/** 面向前端的登录、登出与当前用户查询接口。 */
@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AuthController implements AuthWebApi {

    private final AuthService authService;
    private final AuthWebConverter authWebConverter;

    @Override
    public Result<LoginRespDTO> login(LoginReqDTO req) {
        return Result.ok(authWebConverter.toLoginResponse(authService.login(req.getUsername(), req.getPassword())));
    }

    @Override
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    @Override
    public Result<UserInfoDTO> getUserInfo() {
        return Result.ok(authWebConverter.toUserInfo(authService.getCurrentUser()));
    }

    /** 将应用层业务拒绝转换为 HTTP 200 和通用失败码。 */
    @ExceptionHandler(AuthFailure.class)
    public Result<Void> handleAuthFailure(AuthFailure failure) {
        return Result.fail(failure.getMessage());
    }
}
