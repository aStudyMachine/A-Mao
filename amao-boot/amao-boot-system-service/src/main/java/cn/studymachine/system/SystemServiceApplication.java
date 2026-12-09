package cn.studymachine.system;

import cn.studymachine.system.infrastructure.persistence.mapper.SysDictValueMapper;
import cn.studymachine.user.rpc.client.UserPermClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 系统服务启动入口，只扫描系统域的数据访问接口。
 *
 * @author wukun
 * @since 2024/3/5
 */
@SpringBootApplication
@MapperScan(basePackageClasses = SysDictValueMapper.class)
@EnableFeignClients(clients = UserPermClient.class)
public class SystemServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemServiceApplication.class, args);
    }
}
