package cn.studymachine.system.infrastructure.rpc;

import cn.studymachine.common.web.Result;
import cn.studymachine.system.application.model.UserPermissions;
import cn.studymachine.system.application.port.UserPermissionQuery;
import cn.studymachine.user.rpc.api.GetUserPermReqDTO;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import cn.studymachine.user.rpc.client.UserPermissionFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 通过用户域提供的 {@link UserPermissionFeignClient} 实现系统域的权限查询端口。
 *
 * <p>HTTP 契约：{@code POST /api/rpc/user/getUserPerm} → {@code Result<GetUserPermRespDTO>}。
 * 远程失败或 Result 非 0 时返回空权限（不抛错），由调用方鉴权拒绝。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class FeignUserPermissionQuery implements UserPermissionQuery {

    private final UserPermissionFeignClient userPermissionFeignClient;
    private final UserPermRpcConverter userPermRpcConverter;

    @Override
    public UserPermissions getUserPerm(Long userId) {
        if (userId == null) {
            return new UserPermissions();
        }
        try {
            GetUserPermReqDTO req = new GetUserPermReqDTO();
            req.setUserId(userId);
            Result<GetUserPermRespDTO> result = userPermissionFeignClient.getUserPerm(req);
            if (result == null || result.getCode() == null || result.getCode() != 0 || result.getData() == null) {
                log.warn("用户权限RPC未命中: userId={} code={}", userId, result == null ? null : result.getCode());
                return new UserPermissions();
            }
            UserPermissions data = userPermRpcConverter.toUserPermissions(result.getData());
            if (data.getRoles() == null) {
                data.setRoles(Collections.emptyList());
            }
            if (data.getPermissions() == null) {
                data.setPermissions(Collections.emptyList());
            }
            return data;
        } catch (Exception e) {
            log.error("用户权限RPC失败: userId={} err={}", userId, e.getMessage());
            return new UserPermissions();
        }
    }
}
