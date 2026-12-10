package cn.studymachine.user.adapter.web;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.adapter.web.dto.LoginReqDTO;
import cn.studymachine.user.adapter.web.dto.LoginRespDTO;
import cn.studymachine.user.adapter.web.dto.UserInfoDTO;
import cn.studymachine.user.application.AuthFailure;
import cn.studymachine.user.application.AuthService;
import cn.studymachine.user.application.UserPermissionService;
import cn.studymachine.user.application.model.CurrentUser;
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
    private final UserPermissionService userPermissionService;
    private final AuthWebConverter authWebConverter;

    /**
     * 使用用户名和密码登录。
     *
     * @param req 登录请求
     * @return 登录令牌，凭据错误或账号禁用时返回业务失败
     */
    @PostMapping("/login")
    public Result<LoginRespDTO> login(@Valid @RequestBody LoginReqDTO req) {
        return Result.ok(authWebConverter.toLoginResponse(authService.login(req.getUsername(), req.getPassword())));
    }

    /**
     * 注销当前登录会话。
     *
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    /**
     * 查询当前登录用户及其角色、权限标识。
     *
     * @return 当前用户摘要，登录会话对应的用户不存在时返回 HTTP 200 和业务失败码 1，
     *         消息为「用户不存在」
     */
    @PostMapping("/getUserInfo")
    public Result<UserInfoDTO> getUserInfo() {
        CurrentUser user = authService.getCurrentUser();
        return Result.ok(authWebConverter.toUserInfo(user, userPermissionService.getUserPerm(user.getId())));
    }

    /** 将应用层业务拒绝转换为 HTTP 200 和通用失败码。 */
    @ExceptionHandler(AuthFailure.class)
    public Result<Void> handleAuthFailure(AuthFailure failure) {
        return Result.fail(failure.getMessage());
    }
}
