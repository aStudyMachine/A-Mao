package cn.studymachine.system.adapter.web;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.studymachine.common.web.Result;
import cn.studymachine.system.adapter.web.dto.DictValueResponse;
import cn.studymachine.system.adapter.web.dto.ListDictValuesReqDTO;
import cn.studymachine.system.api.DictQueryFacade;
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

    private final DictQueryFacade dictQueryFacade;
    private final DictWebConverter dictWebConverter;

    /** 校验权限后，按字典键查询对应的值。 */
    @SaCheckPermission("sys:dict:list")
    @PostMapping("/listDictValues")
    public Result<List<DictValueResponse>> listDictValues(@Valid @RequestBody ListDictValuesReqDTO req) {
        return Result.ok(dictWebConverter.toResponseList(dictQueryFacade.listDictValues(req.getDictKey())));
    }
}
