package cn.studymachine.common.core.constant;

/**
 * 项目级全局常量定义
 *
 * @author wukun
 * @since 2023/12/25
 */
public class GlobalConst {


    /**
     * 后端接口统一前缀
     * 包括直接提供给前端的接口, 以及内部服务之间的调用接口
     */
    public static final String BASE_API_PREFIX = "/api";

    /**
     * HTTP 链路追踪头及 MDC 共用的键名，跨服务请求沿用该标识。
     */
    public static final String TRACE_ID_KEY = "traceId";
}
