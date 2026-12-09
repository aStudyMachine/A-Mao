package cn.studymachine.system.infrastructure.rpc;

import cn.studymachine.system.application.model.UserPermissions;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import org.mapstruct.Mapper;

/** 将用户域的 RPC 响应转换为系统域的授权查询结果。 */
@Mapper(componentModel = "spring")
public interface UserPermRpcConverter {

    UserPermissions toUserPermissions(GetUserPermRespDTO response);
}
