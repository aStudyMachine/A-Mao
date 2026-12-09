package cn.studymachine.user.application.model;

import lombok.Data;

/** 用户域内按主键查询得到的账号摘要。 */
@Data
public class UserSummary {

    /** 用户主键（t_sys_user.id） */
    private Long id;

    /** 登录用户名（全局唯一，逻辑删除下的唯一键语义见域机制） */
    private String username;
}
