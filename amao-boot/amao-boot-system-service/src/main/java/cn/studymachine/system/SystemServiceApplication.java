package cn.studymachine.system;

import cn.studymachine.system.infrastructure.persistence.mapper.SysDictValueMapper;
import cn.studymachine.user.rpc.client.UserPermissionFeignClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 系统服务启动入口，扫描系统域 Mapper 并注册所需的 Feign 客户端。
 *
 * @author wukun
 * @since 2024/3/5
 */
@SpringBootApplication
@MapperScan(basePackageClasses = SysDictValueMapper.class)
@EnableFeignClients(clients = UserPermissionFeignClient.class)
public class SystemServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemServiceApplication.class, args);
    }
}
