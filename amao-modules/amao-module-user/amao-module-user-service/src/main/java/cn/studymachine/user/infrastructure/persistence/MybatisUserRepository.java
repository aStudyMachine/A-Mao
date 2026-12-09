package cn.studymachine.user.infrastructure.persistence;

import cn.studymachine.user.domain.UserAccount;
import cn.studymachine.user.domain.UserRepository;
import cn.studymachine.user.infrastructure.persistence.converter.UserAccountConverter;
import cn.studymachine.user.infrastructure.persistence.mapper.SysUserMapper;
import cn.studymachine.user.infrastructure.persistence.model.SysUserModel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/** 使用 MyBatis-Plus 查询未删除的用户账号。 */
@Repository
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class MybatisUserRepository implements UserRepository {

    private final SysUserMapper sysUserMapper;
    private final UserAccountConverter userAccountConverter;

    @Override
    public UserAccount findById(Long id) {
        return userAccountConverter.toDomain(sysUserMapper.selectById(id));
    }

    @Override
    public UserAccount findByUsername(String username) {
        SysUserModel user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserModel>()
                .eq(SysUserModel::getUsername, username));
        return userAccountConverter.toDomain(user);
    }
}
