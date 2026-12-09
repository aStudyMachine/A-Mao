package cn.studymachine.system.web.api;

import cn.studymachine.common.web.Result;
import cn.studymachine.system.web.api.dto.DictValueResponse;
import cn.studymachine.system.web.api.dto.ListDictValuesReqDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/** 面向前端的字典查询契约。 */
@RequestMapping("/dict")
public interface SysDictWebApi {

    /**
     * 按字典键查询字典值，需要 {@code sys:dict:list} 权限。
     *
     * @param req 字典查询请求
     * @return 字典值列表，无匹配项时返回空列表
     */
    @PostMapping("/listDictValues")
    Result<List<DictValueResponse>> listDictValues(@Valid @RequestBody ListDictValuesReqDTO req);
}
