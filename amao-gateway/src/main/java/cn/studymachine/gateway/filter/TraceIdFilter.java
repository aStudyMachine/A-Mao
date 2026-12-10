package cn.studymachine.gateway.filter;

import cn.hutool.v7.core.data.id.IdUtil;
import cn.studymachine.common.core.constant.GlobalConst;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 入口 traceId：透传合法值，缺失或非法时生成，并把最终值放进 MDC 与转发请求头。
 */
@Component
public class TraceIdFilter extends OncePerRequestFilter {

    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String traceId = request.getHeader(GlobalConst.TRACE_ID_KEY);
        if (traceId == null || !TRACE_ID_PATTERN.matcher(traceId).matches()) {
            traceId = IdUtil.simpleUUID();
        }
        MDC.put(GlobalConst.TRACE_ID_KEY, traceId);
        try {
            chain.doFilter(new TraceIdRequestWrapper(request, traceId), response);
        } finally {
            // 下游已回写同名响应头时不再重复追加；仅网关本地错误（未转发）时补写。
            if (!response.isCommitted() && !response.containsHeader(GlobalConst.TRACE_ID_KEY)) {
                response.setHeader(GlobalConst.TRACE_ID_KEY, traceId);
            }
            MDC.remove(GlobalConst.TRACE_ID_KEY);
        }
    }

    private static final class TraceIdRequestWrapper extends HttpServletRequestWrapper {

        private final String traceId;

        private TraceIdRequestWrapper(HttpServletRequest request, String traceId) {
            super(request);
            this.traceId = traceId;
        }

        @Override
        public String getHeader(String name) {
            if (GlobalConst.TRACE_ID_KEY.equalsIgnoreCase(name)) {
                return traceId;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (GlobalConst.TRACE_ID_KEY.equalsIgnoreCase(name)) {
                return Collections.enumeration(List.of(traceId));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = new ArrayList<>(Collections.list(super.getHeaderNames()));
            boolean present = names.stream().anyMatch(GlobalConst.TRACE_ID_KEY::equalsIgnoreCase);
            if (!present) {
                names.add(GlobalConst.TRACE_ID_KEY);
            }
            return Collections.enumeration(names);
        }
    }
}
