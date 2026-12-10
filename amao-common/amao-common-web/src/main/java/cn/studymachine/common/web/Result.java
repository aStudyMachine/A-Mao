package cn.studymachine.common.web;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * 请求 result 对象.
 *
 * @param <T> the type parameter
 * @author wukun
 * @since 2023 /12/21
 */
@Data
@Accessors(chain = true)
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码. 0:请求成功 , 其他值均表示请求发生错误.
     */
    private Integer code;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 错误消息.
     */
    private String message;

    public static <T> Result<T> ok() {
        return build(null, ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage());
    }

    public static <T> Result<T> ok(T data) {
        return build(data, ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage());
    }


    // -------------------

    public static <T> Result<T> fail(String msg) {
        return build(null, ResultCode.FAILURE.getCode(), msg);
    }

    public static <T> Result<T> fail(ResultCode code) {
        return fail(code.getCode(), code.getMessage());
    }

    public static <T> Result<T> fail(ResultCode code, String msg) {
        return fail(code.getCode(), msg);
    }

    /**
     * 构造没有响应数据的失败结果，保留调用方指定的业务错误码。
     * 失败路径误传成功码时按通用失败处理。
     *
     * @param code 非零错误码
     * @param msg 可返回给客户端的错误说明
     * @param <T> 响应数据类型
     * @return 失败响应
     */
    public static <T> Result<T> fail(int code, String msg) {
        int failureCode = code == ResultCode.SUCCESS.getCode() ? ResultCode.FAILURE.getCode() : code;
        return build(null, failureCode, msg);
    }



    // -------------------

    private static <T> Result<T> build(T data, int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setData(data);
        result.setMessage(msg);
        return result;
    }
}
