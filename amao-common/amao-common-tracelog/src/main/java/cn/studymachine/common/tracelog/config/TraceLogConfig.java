package cn.studymachine.common.tracelog.config;

import cn.studymachine.common.tracelog.aspect.TraceLogAspect;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * 引入 tracelog starter 后注册方法级日志切面。
 *
 * @author wukun
 * @since 2024/6/8
 */
@AutoConfiguration
@Import(TraceLogAspect.class)
public class TraceLogConfig {
}
