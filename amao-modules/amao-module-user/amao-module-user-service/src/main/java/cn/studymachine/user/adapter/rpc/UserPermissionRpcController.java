package cn.studymachine.user.adapter.rpc;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.application.UserPermissionService;
import cn.studymachine.user.rpc.api.GetUserPermReqDTO;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import cn.studymachine.user.rpc.api.UserPermRpcPaths;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户权限内部 RPC，供已接入用户域客户端的服务查询角色和权限。
 *
 * <p>路径挂在 /api/rpc/** 放行清单（ADR-0001）；本期无内部签名。
 * 统一 POST + 动词开头 camelCase 路径，参数走请求体（配置与接口参考 §2）。</p>
 */
@RestController
@RequestMapping(UserPermRpcPaths.BASE_PATH)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserPermissionRpcController {

    private final UserPermissionService userPermissionService;
    private final UserPermRpcConverter userPermRpcConverter;

    /**
     * 按 userId 查询角色/权限标识。
     */
    @PostMapping(UserPermRpcPaths.GET_USER_PERM)
    public Result<GetUserPermRespDTO> getUserPerm(@Valid @RequestBody GetUserPermReqDTO req) {
        return Result.ok(userPermRpcConverter.toResponse(userPermissionService.getUserPerm(req.getUserId())));
    }
}
