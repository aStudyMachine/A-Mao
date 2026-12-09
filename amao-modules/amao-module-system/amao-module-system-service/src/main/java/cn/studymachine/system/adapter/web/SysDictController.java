package cn.studymachine.system.adapter.web;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.studymachine.common.web.Result;
import cn.studymachine.system.adapter.web.dto.DictValueResponse;
import cn.studymachine.system.adapter.web.dto.ListDictValuesReqDTO;
import cn.studymachine.system.application.DictQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 面向前端的字典查询接口。 */
@RestController
@RequestMapping("/dict")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SysDictController {

    private final DictQueryService dictQueryService;
    private final DictWebConverter dictWebConverter;

    /**
     * 按字典键查询字典值，需要 {@code sys:dict:list} 权限。
     *
     * @param req 字典查询请求
     * @return 字典值列表，无匹配项时返回空列表
     */
    @PostMapping("/listDictValues")
    @SaCheckPermission("sys:dict:list")
    public Result<List<DictValueResponse>> listDictValues(@Valid @RequestBody ListDictValuesReqDTO req) {
        return Result.ok(dictWebConverter.toResponseList(dictQueryService.listDictValues(req.getDictKey())));
    }
}
