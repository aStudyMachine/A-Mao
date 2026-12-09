package cn.studymachine.system.infrastructure.rpc;

import cn.studymachine.user.api.dto.UserPermDTO;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import org.mapstruct.Mapper;

/** 将远程权限响应转换为调用方使用的 Java 门面结果。 */
@Mapper(componentModel = "spring")
public interface UserPermRpcConverter {

    UserPermDTO toFacadeResult(GetUserPermRespDTO response);
}
