package cn.studymachine.user.infrastructure.persistence.mapper;

import cn.studymachine.user.infrastructure.persistence.dataobject.SysUserRoleDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联 Mapper。
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRoleDO> {
}
