package cn.studymachine.common.web.config;

import cn.hutool.v7.core.exception.ExceptionUtil;
import cn.studymachine.common.web.Result;
import cn.studymachine.common.web.ResultCode;
import cn.studymachine.common.web.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 将 MVC 请求错误和业务异常转换为统一响应。各模块的专用异常处理器先于本处理器分发。
 *
 * @author wukun
 * @since 2023/12/25
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /*---------------------------------------------- Fields ~ ----------------------------------------------*/


    /*---------------------------------------------- Methods ~ ----------------------------------------------*/

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleError(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.error("缺少请求参数, msg:{}  请求uri:{}", e.getMessage(), request.getRequestURI());
        String message = String.format("缺少必要的请求参数: %s", e.getParameterName());
        return Result.fail(ResultCode.PARAM_MISS, message);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class,})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleError(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.warn("请求参数格式错误, field={}, uri={}", e.getName(), request.getRequestURI());
        String message = String.format("请求参数格式错误: %s", e.getName());
        return Result.fail(ResultCode.PARAM_TYPE_ERROR, message);
    }

    /**
     * 请求体缺失、JSON 语法错误或字段类型不匹配时统一返回 400。
     * 解析异常可能携带原始请求内容，日志只记录访问路径。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleUnreadableBody(HttpServletRequest request) {
        log.warn("请求体无法解析, uri={}", request.getRequestURI());
        return Result.fail(ResultCode.PARAM_BIND_ERROR, "请求体缺失或 JSON 格式错误");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleError(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("参数验证失败, uri={}", request.getRequestURI());
        return handleError(e.getBindingResult());
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleError(BindException e, HttpServletRequest request) {
        log.warn("参数绑定失败, uri={}", request.getRequestURI());
        return handleError(e.getBindingResult());
    }

    private Result<Void> handleError(BindingResult result) {
        FieldError error = result.getFieldError();
        if (error != null) {
            String message = String.format("%s:%s", error.getField(), error.getDefaultMessage());
            return Result.fail(ResultCode.PARAM_BIND_ERROR, message);
        }
        // 类级校验可能只有对象错误，仍按参数绑定失败返回 400。
        ObjectError globalError = result.getGlobalError();
        return globalError == null
                ? Result.fail(ResultCode.PARAM_BIND_ERROR)
                : Result.fail(ResultCode.PARAM_BIND_ERROR, globalError.getDefaultMessage());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleError(NoHandlerFoundException e, HttpServletRequest request) {
        log.error("404没找到请求:{} 请求uri:{}", e.getMessage(), request.getRequestURI());
        return Result.fail(ResultCode.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> handleError(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.error("不支持当前请求方法:{} 请求uri:{}", e.getMessage(), request.getRequestURI());
        return Result.fail(ResultCode.METHOD_NOT_SUPPORTED, e.getMessage());
    }


    /**
     * 可预期的业务失败使用 HTTP 200，响应体保留异常携带的错误码。
     */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleError(BizException e) {
        log.warn("业务异常: code={} message={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleError(Exception e) {
        log.error("未定义服务器异常:{}", e.getMessage(), ExceptionUtil.getRootCause(e));
        return Result.fail(ResultCode.INTERNAL_SERVER_ERROR);
    }

}
