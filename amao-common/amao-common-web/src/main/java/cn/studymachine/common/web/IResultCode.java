package cn.studymachine.common.web;

/**
 * @author wukun
 * @since 2023/12/25
 */
public interface IResultCode {

    /**
     * 消息
     *
     * @return 状态说明
     */
    String getMessage();

    /**
     * 状态码
     *
     * @return 状态码数值
     */
    int getCode();

}
