package cn.studymachine.user.web.api;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.web.api.dto.LoginReqDTO;
import cn.studymachine.user.web.api.dto.LoginRespDTO;
import cn.studymachine.user.web.api.dto.UserInfoDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** 面向前端的登录、登出和当前用户查询契约。 */
@RequestMapping("/auth")
public interface AuthWebApi {

    /**
     * 使用用户名和密码登录。
     *
     * @param req 登录请求
     * @return 登录令牌，凭据错误或账号禁用时返回业务失败
     */
    @PostMapping("/login")
    Result<LoginRespDTO> login(@Valid @RequestBody LoginReqDTO req);

    /**
     * 注销当前登录会话。
     *
     * @return 操作结果
     */
    @PostMapping("/logout")
    Result<Void> logout();

    /**
     * 查询当前登录用户。
     *
     * @return 当前用户摘要
     */
    @PostMapping("/getUserInfo")
    Result<UserInfoDTO> getUserInfo();
}
