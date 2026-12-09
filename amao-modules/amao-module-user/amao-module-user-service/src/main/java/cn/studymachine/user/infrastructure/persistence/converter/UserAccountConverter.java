package cn.studymachine.user.infrastructure.persistence.converter;

import cn.studymachine.user.domain.UserAccount;
import cn.studymachine.user.infrastructure.persistence.model.SysUserModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** 将用户行映射到业务所需的账号状态。 */
@Mapper(componentModel = "spring")
public interface UserAccountConverter {

    @Mapping(source = "password", target = "passwordHash")
    UserAccount toDomain(SysUserModel model);
}
