package cn.studymachine.common.tracelog.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 记录方法级链路日志。默认只记录方法和执行结果，可选记录参数数量或返回类型。
 *
 * @author wukun
 * @since 2024/6/8
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface TraceLog {

    /**
     * 方法退出时清理由切面创建的 traceId，已有的上游 traceId 由其创建者管理。
     */
    boolean clearTraceId() default true;

    /**
     * 是否记录返回类型。
     */
    boolean printOutParam() default false;

    /**
     * 是否记录参数数量。
     */
    boolean printInParam() default false;
}
