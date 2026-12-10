package cn.studymachine.user.application.model;

import lombok.Value;

/** 当前登录用户的可展示信息。 */
@Value
public class CurrentUser {
    Long id;
    String username;
    String realName;
}
