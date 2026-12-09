package cn.studymachine.user.rpc.api;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/** 用户权限 RPC 响应数据。 */
@Data
public class GetUserPermRespDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 被查询用户的主键。 */
    private Long userId;

    /** 去重后的角色标识，无角色时为空列表。 */
    private List<String> roles;

    /** 去重后的权限标识，无权限时为空列表。 */
    private List<String> permissions;
}
