package cn.studymachine.user.rpc.client;

import cn.studymachine.common.web.Result;
import cn.studymachine.user.rpc.api.GetUserPermReqDTO;
import cn.studymachine.user.rpc.api.GetUserPermRespDTO;
import cn.studymachine.user.rpc.api.UserPermRpcPaths;
import feign.FeignException;
import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import static cn.studymachine.common.core.constant.GlobalConst.BASE_API_PREFIX;
import static cn.studymachine.common.core.constant.GlobalConst.TRACE_ID_KEY;

/**
 * 用户域 RPC 契约提供的权限查询客户端。调用方在启动模块启用后，Feign 按服务名发现 user-service。
 *
 * <p>路由与提供方共用 {@link UserPermRpcPaths}，请求体和响应沿用该服务的 DTO。</p>
 */
@FeignClient(
        name = "user-service",
        path = BASE_API_PREFIX + UserPermRpcPaths.BASE_PATH,
        configuration = UserPermissionFeignClient.TraceConfiguration.class)
public interface UserPermissionFeignClient {

    /**
     * 按用户主键查询角色和权限标识。
     *
     * @param req 包含用户主键的查询请求，不得为 {@code null}
     * @return 权限查询结果，用户不存在时返回成功且数据为 {@code null}
     * @throws IllegalArgumentException 查询请求为 {@code null} 时
     * @throws FeignException 服务端拒绝无效请求或返回其他 HTTP 错误时
     */
    @PostMapping(UserPermRpcPaths.GET_USER_PERM)
    Result<GetUserPermRespDTO> getUserPerm(@RequestBody GetUserPermReqDTO req);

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
