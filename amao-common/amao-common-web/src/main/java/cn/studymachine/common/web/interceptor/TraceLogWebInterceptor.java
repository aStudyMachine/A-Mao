package cn.studymachine.common.web.interceptor;

import cn.hutool.v7.core.data.id.IdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.regex.Pattern;

import static cn.studymachine.common.core.constant.GlobalConst.TRACE_ID_KEY;


/**
 * 为 HTTP 请求绑定链路标识，并通过同名响应头返回，供调用方关联日志。
 *
 * @author wukun
 * @since 2023/12/21
 */
@Slf4j
public class TraceLogWebInterceptor implements HandlerInterceptor {

    // 跨服务只透传长度可控的标识，其他请求头取值由服务生成新的标识。
    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String traceId = request.getHeader(TRACE_ID_KEY);
        if (traceId == null || !TRACE_ID_PATTERN.matcher(traceId).matches()) {
            traceId = IdUtil.simpleUUID();
        }
        MDC.put(TRACE_ID_KEY, traceId);
        log.debug("------------ 请求方法:[{}] , 请求uri:[{}] start ------------", request.getMethod(), request.getRequestURI());

        response.setHeader(TRACE_ID_KEY, traceId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        log.debug("------------ 请求方法:[{}] , 请求uri:[{}] end ------------", request.getMethod(), request.getRequestURI());
        MDC.remove(TRACE_ID_KEY);
    }


}
