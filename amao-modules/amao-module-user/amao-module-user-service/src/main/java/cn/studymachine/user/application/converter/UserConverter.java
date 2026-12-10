package cn.studymachine.user.application.converter;

import cn.studymachine.user.application.model.CurrentUser;
import cn.studymachine.user.application.model.UserSummary;
import cn.studymachine.user.domain.UserAccount;
import org.mapstruct.Mapper;

/** 将账号状态转换为应用层用户摘要。 */
@Mapper(componentModel = "spring")
public interface UserConverter {

    /** 无账号时返回 null，摘要仅包含 ID 和用户名。 */
    UserSummary toSummary(UserAccount account);

    /** 提取当前登录用户的可展示信息。 */
    CurrentUser toCurrentUser(UserAccount account);
}
