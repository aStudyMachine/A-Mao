package cn.studymachine.user.adapter.rpc;

import cn.studymachine.user.application.model.UserPermissions;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import org.mapstruct.Mapper;

/** 将用户域应用层查询到的授权转换为 RPC 响应。 */
@Mapper(componentModel = "spring")
public interface UserPermRpcConverter {

    GetUserPermRespDTO toResponse(UserPermissions permissions);
}
