package cn.studymachine.user.adapter.web.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 当前登录用户摘要（getUserInfo 自检接口）。
 *
 * <p>禁止携带密码字段。</p>
 */
@Data
public class UserInfoDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户主键 */
    private Long id;

    /** 登录用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 角色标识列表 */
    private List<String> roles;

    /** 权限标识列表 */
    private List<String> permissions;
}
