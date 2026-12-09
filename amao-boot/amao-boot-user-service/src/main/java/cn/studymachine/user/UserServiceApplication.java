package cn.studymachine.user;

import cn.studymachine.user.infrastructure.persistence.mapper.SysUserMapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户服务启动入口，只扫描用户域的数据访问接口。
 *
 * @author wukun
 * @since 2024/3/5
 */
@SpringBootApplication
@MapperScan(basePackageClasses = SysUserMapper.class)
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
