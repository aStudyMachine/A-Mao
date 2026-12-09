package cn.studymachine.system.adapter.web;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.studymachine.common.web.Result;
import cn.studymachine.system.api.DictQueryFacade;
import cn.studymachine.system.web.api.SysDictWebApi;
import cn.studymachine.system.web.api.dto.DictValueResponse;
import cn.studymachine.system.web.api.dto.ListDictValuesReqDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 面向前端的字典查询接口。 */
@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SysDictController implements SysDictWebApi {

    private final DictQueryFacade dictQueryFacade;
    private final DictWebConverter dictWebConverter;

    @Override
    @SaCheckPermission("sys:dict:list")
    public Result<List<DictValueResponse>> listDictValues(ListDictValuesReqDTO req) {
        return Result.ok(dictWebConverter.toResponseList(dictQueryFacade.listDictValues(req.getDictKey())));
    }
}
