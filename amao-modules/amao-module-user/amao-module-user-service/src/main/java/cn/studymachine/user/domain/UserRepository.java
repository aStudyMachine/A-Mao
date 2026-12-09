package cn.studymachine.user.domain;

/** 用户账号查询端口。查询范围为未删除的账号，找不到时返回 null。 */
public interface UserRepository {

    UserAccount findById(Long id);

    UserAccount findByUsername(String username);
}
