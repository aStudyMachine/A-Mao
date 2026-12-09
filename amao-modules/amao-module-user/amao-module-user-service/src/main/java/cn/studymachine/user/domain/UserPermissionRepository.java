package cn.studymachine.user.domain;

import java.util.List;

/** 已生效的用户授权查询端口。查询结果去重，无数据时返回空列表。 */
public interface UserPermissionRepository {

    List<String> findRoleNames(Long userId);

    List<String> findPermissions(Long userId);
}
