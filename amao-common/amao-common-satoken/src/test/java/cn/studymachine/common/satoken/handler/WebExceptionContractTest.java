package cn.studymachine.common.satoken.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.studymachine.common.web.Result;
import cn.studymachine.common.web.ResultCode;
import cn.studymachine.common.web.config.GlobalExceptionHandler;
import cn.studymachine.common.web.exception.BizException;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 让两个全局异常处理器同时参与 MVC 分发，确认失败响应的 HTTP 状态和业务码。
 */
class WebExceptionContractTest {

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ContractController())
            .setControllerAdvice(new GlobalExceptionHandler(), new SaTokenExceptionHandler())
            .build();

    @Test
    void unreadableJsonReturnsBadRequest() throws Exception {
        mvc.perform(post("/parseBody").contentType(MediaType.APPLICATION_JSON).content("{\"value\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void businessFailureKeepsItsCode() throws Exception {
        mvc.perform(post("/rejectBusiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(100001));
    }

    @Test
    void failureCannotReportSuccess() {
        assertEquals(ResultCode.FAILURE.getCode(), Result.fail(0, "业务拒绝").getCode());
    }

    @Test
    void authenticationAdviceRunsBeforeTheGlobalFallback() throws Exception {
        mvc.perform(post("/requireLogin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
        mvc.perform(post("/requirePermission"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));
    }

    @RestController
    static class ContractController {

        @PostMapping("/parseBody")
        void parseBody(@RequestBody Payload body) {
            // 只验证请求体解析，格式错误时不会进入此方法。
        }

        @PostMapping("/rejectBusiness")
        void rejectBusiness() {
            throw new BizException(100001, "业务拒绝");
        }

        @PostMapping("/requireLogin")
        void requireLogin() {
            throw new NotLoginException("请求未授权", "login", NotLoginException.NOT_TOKEN);
        }

        @PostMapping("/requirePermission")
        void requirePermission() {
            throw new NotPermissionException("test:read");
        }
    }

    @Data
    static class Payload {
        private String value;
    }
}
