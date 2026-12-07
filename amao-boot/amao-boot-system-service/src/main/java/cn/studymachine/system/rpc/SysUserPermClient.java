package cn.studymachine.system.rpc;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.api.dto.GetUserPermReqDTO;
import cn.studymachine.user.api.dto.UserPermDTO;
import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import static cn.studymachine.common.core.constant.GlobalConst.TRACE_ID_KEY;

/**
 * user-service 权限 RPC HTTP 契约（Feign 按服务名经 Nacos 注册发现 + LoadBalancer 寻址）。
 *
 * <p>路径与 {@code SysUserRpcController} 对齐：完整路径含 /api 前缀。
 * 统一 POST，参数走请求体（配置与接口参考 §2）。</p>
 */
@FeignClient(
        name = "user-service",
        path = "/api/rpc/user",
        configuration = SysUserPermClient.TraceConfiguration.class)
public interface SysUserPermClient {

    /**
     * 按 userId 查询角色/权限标识。
     *
     * @param req 查询请求（userId）
     * @return Result 包装的权限 DTO
     */
    @PostMapping("/getUserPerm")
    Result<UserPermDTO> getUserPerm(@RequestBody GetUserPermReqDTO req);

    /**
     * 仅应用于权限 RPC 的 Feign 配置，沿用当前请求的 traceId 作为下游请求头。
     */
    class TraceConfiguration {

        /**
         * 在 Feign 发出请求前读取当前线程的链路标识。
         *
         * @return 链路标识透传拦截器
         */
        @Bean
        RequestInterceptor traceIdInterceptor() {
            return request -> {
                String traceId = MDC.get(TRACE_ID_KEY);
                if (traceId != null) {
                    request.header(TRACE_ID_KEY, traceId);
                }
            };
        }
    }
}
