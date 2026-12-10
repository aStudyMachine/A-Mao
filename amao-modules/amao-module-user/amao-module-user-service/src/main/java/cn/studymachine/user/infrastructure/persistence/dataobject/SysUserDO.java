package cn.studymachine.user.infrastructure.persistence.dataobject;

import cn.studymachine.common.datasource.bean.BaseDO;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * SysUserDO
 *
 * @author wukun
 * @since 2024/12/8
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("t_sys_user")
public class SysUserDO extends BaseDO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码散列
     */
    @ToString.Exclude
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态 1:正常 0:禁用
     */
    private Integer status;

    /**
     * 删除状态 1:已删除 0:未删除
     */
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;


}
