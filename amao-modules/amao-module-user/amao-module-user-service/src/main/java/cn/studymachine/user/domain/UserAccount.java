package cn.studymachine.user.domain;

import lombok.ToString;
import lombok.Value;

/** 登录和用户查询所需的用户状态。密码哈希仅用于凭据校验。 */
@Value
@ToString(onlyExplicitlyIncluded = true)
public class UserAccount {

    @ToString.Include
    Long id;
    String username;
    String realName;
    String passwordHash;
    Integer status;

    /** 只有正常状态的账号允许建立会话。 */
    public boolean isEnabled() {
        return Integer.valueOf(1).equals(status);
    }
}
