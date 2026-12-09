package cn.studymachine.user.application.converter;

import cn.studymachine.user.api.dto.UserDTO;
import cn.studymachine.user.domain.UserAccount;
import org.mapstruct.Mapper;

/** 将账号状态转换为跨域用户摘要。 */
@Mapper(componentModel = "spring")
public interface UserConverter {

    /** 无账号时返回 null，跨域摘要仅包含 ID 和用户名。 */
    UserDTO toDTO(UserAccount account);
}
