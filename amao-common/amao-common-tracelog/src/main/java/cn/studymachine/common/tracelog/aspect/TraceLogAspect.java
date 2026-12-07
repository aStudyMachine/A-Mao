package cn.studymachine.common.tracelog.aspect;

import cn.hutool.v7.core.data.id.IdUtil;
import cn.studymachine.common.tracelog.annotation.TraceLog;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;

import static cn.studymachine.common.core.constant.GlobalConst.TRACE_ID_KEY;

/**
 * 在调用者的链路上下文中记录方法执行，参数和返回值内容留在业务层。
 *
 * @author wukun
 * @since 2024/12/7
 */
@Slf4j
@Aspect
public class TraceLogAspect {

    /**
     * 继承或创建本次调用的链路标识，原样返回结果或抛出业务异常。
     *
     * @param joinPoint 被调用的方法
     * @param traceLog 该方法的日志选项
     * @return 被调用方法的返回值
     * @throws Throwable 被调用方法抛出的异常
     */
    @Around("@annotation(traceLog)")
    public Object traceLog(ProceedingJoinPoint joinPoint, TraceLog traceLog) throws Throwable {
        boolean ownsTraceId = MDC.get(TRACE_ID_KEY) == null;
        if (ownsTraceId) {
            MDC.put(TRACE_ID_KEY, IdUtil.simpleUUID());
        }

        String method = joinPoint.getSignature().toShortString();
        try {
            if (traceLog.printInParam()) {
                log.debug("方法入参, method={}, count={}", method, joinPoint.getArgs().length);
            }
            Object result = joinPoint.proceed();
            if (traceLog.printOutParam()) {
                String resultType = result == null ? "null" : result.getClass().getSimpleName();
                log.debug("方法返回, method={}, type={}", method, resultType);
            }
            log.debug("方法执行成功, method={}", method);
            return result;
        } catch (Throwable failure) {
            log.debug("方法执行失败, method={}, failure={}", method, failure.getClass().getSimpleName());
            throw failure;
        } finally {
            // 被注解的方法共享调用者的 MDC。异常退出时同样只清理本切面的标识。
            if (ownsTraceId && traceLog.clearTraceId()) {
                MDC.remove(TRACE_ID_KEY);
            }
        }
    }
}
