package cn.studymachine.user.adapter.web;

import cn.studymachine.user.adapter.web.dto.LoginRespDTO;
import cn.studymachine.user.adapter.web.dto.UserInfoDTO;
import cn.studymachine.user.application.model.CurrentUser;
import cn.studymachine.user.application.model.UserPermissions;
import cn.studymachine.user.application.port.UserSession.SessionToken;
import org.mapstruct.Mapper;

/** 将登录用例结果映射为前端接口响应。 */
@Mapper(componentModel = "spring")
public interface AuthWebConverter {

    LoginRespDTO toLoginResponse(SessionToken token);

    UserInfoDTO toUserInfo(CurrentUser user, UserPermissions permissions);
}
