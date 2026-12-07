package cn.studymachine.common.tracelog.aspect;

import cn.studymachine.common.tracelog.annotation.TraceLog;
import cn.studymachine.common.tracelog.config.TraceLogConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;

import static cn.studymachine.common.core.constant.GlobalConst.TRACE_ID_KEY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 通过实际 Spring 代理验证方法级链路标识的创建、继承和清理。
 */
class TraceLogAspectTest {

    @AfterEach
    void cleanThreadContext() {
        MDC.remove(TRACE_ID_KEY);
    }

    @Test
    void keepsTheCallersTraceId() {
        try (var context = new AnnotationConfigApplicationContext(TestConfig.class)) {
            TracedOperation operation = context.getBean(TracedOperation.class);
            MDC.put(TRACE_ID_KEY, "upstream-trace");
            assertEquals("upstream-trace", operation.currentTraceId());
            assertEquals("upstream-trace", MDC.get(TRACE_ID_KEY));
        }
    }

    @Test
    void cleansItsOwnTraceIdOnSuccessAndFailure() {
        try (var context = new AnnotationConfigApplicationContext(TestConfig.class)) {
            TracedOperation operation = context.getBean(TracedOperation.class);
            assertNotNull(operation.currentTraceId());
            assertNull(MDC.get(TRACE_ID_KEY));
            IllegalStateException failure = assertThrows(IllegalStateException.class, operation::reject);
            assertEquals("拒绝示例操作", failure.getMessage());
            assertNull(MDC.get(TRACE_ID_KEY));
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAspectJAutoProxy
    @Import(TraceLogConfig.class)
    static class TestConfig {

        @Bean
        TracedOperation tracedOperation() {
            return new TracedOperation();
        }
    }

    static class TracedOperation {

        @TraceLog
        public String currentTraceId() {
            return MDC.get(TRACE_ID_KEY);
        }

        @TraceLog
        public void reject() {
            throw new IllegalStateException("拒绝示例操作");
        }
    }
}
