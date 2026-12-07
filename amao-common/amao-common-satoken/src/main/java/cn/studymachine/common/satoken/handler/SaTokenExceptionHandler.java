package cn.studymachine.common.satoken.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import cn.studymachine.common.web.Result;
import cn.studymachine.common.web.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Sa-Token 异常统一映射为 Result（HTTP 200 + body.code）。
 *
 * <p>在通用异常处理器之前处理鉴权异常，避免 HTTP 200 的业务码被映射成 HTTP 500。</p>
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class SaTokenExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleError(NotLoginException e) {
        log.warn("未登录, type={}", e.getType());
        return Result.fail(ResultCode.UN_AUTHORIZED, "请求未授权");
    }

    @ExceptionHandler(NotPermissionException.class)
    public Result<Void> handleError(NotPermissionException e) {
        log.warn("无权限, code={}", e.getCode());
        return Result.fail(ResultCode.REQ_REJECT, "请求被拒绝");
    }

    @ExceptionHandler(NotRoleException.class)
    public Result<Void> handleError(NotRoleException e) {
        log.warn("无角色, code={}", e.getCode());
        return Result.fail(ResultCode.REQ_REJECT, "请求被拒绝");
    }

    @ExceptionHandler(SaTokenException.class)
    public Result<Void> handleError(SaTokenException e) {
        log.error("鉴权组件异常, type={}, code={}", e.getClass().getSimpleName(), e.getCode());
        return Result.fail(ResultCode.FAILURE);
    }
}
