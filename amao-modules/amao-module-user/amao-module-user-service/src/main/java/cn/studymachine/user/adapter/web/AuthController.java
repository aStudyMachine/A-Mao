package cn.studymachine.user.adapter.web;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.adapter.web.dto.LoginReqDTO;
import cn.studymachine.user.adapter.web.dto.LoginRespDTO;
import cn.studymachine.user.adapter.web.dto.UserInfoDTO;
import cn.studymachine.user.application.AuthFailure;
import cn.studymachine.user.application.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 面向前端的登录、登出与当前用户查询接口。 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AuthController {

    private final AuthService authService;
    private final AuthWebConverter authWebConverter;

    /** 校验请求参数并调用登录用例。 */
    @PostMapping("/login")
    public Result<LoginRespDTO> login(@Valid @RequestBody LoginReqDTO req) {
        return Result.ok(authWebConverter.toLoginResponse(authService.login(req.getUsername(), req.getPassword())));
    }

    /** 注销当前会话。 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    /** 返回当前用户的基本信息。 */
    @PostMapping("/getUserInfo")
    public Result<UserInfoDTO> getUserInfo() {
        return Result.ok(authWebConverter.toUserInfo(authService.getCurrentUser()));
    }

    /** 将应用层业务拒绝转换为 HTTP 200 和通用失败码。 */
    @ExceptionHandler(AuthFailure.class)
    public Result<Void> handleAuthFailure(AuthFailure failure) {
        return Result.fail(failure.getMessage());
    }
}
