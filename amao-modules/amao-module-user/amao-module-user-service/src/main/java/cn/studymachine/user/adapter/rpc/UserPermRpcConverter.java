package cn.studymachine.user.adapter.rpc;

import cn.studymachine.user.api.dto.UserPermDTO;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import org.mapstruct.Mapper;

/** 将用户权限门面的结果转换为 RPC 响应。 */
@Mapper(componentModel = "spring")
public interface UserPermRpcConverter {

    GetUserPermRespDTO toResponse(UserPermDTO permissions);
}
