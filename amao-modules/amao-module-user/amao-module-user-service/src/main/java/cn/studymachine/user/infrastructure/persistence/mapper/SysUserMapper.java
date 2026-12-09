package cn.studymachine.user.infrastructure.persistence.mapper;

import cn.studymachine.user.infrastructure.persistence.model.SysUserModel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUserModel> {

}