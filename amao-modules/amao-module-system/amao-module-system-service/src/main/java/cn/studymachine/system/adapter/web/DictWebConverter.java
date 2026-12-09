package cn.studymachine.system.adapter.web;

import cn.studymachine.system.api.dto.DictValueDTO;
import cn.studymachine.system.web.api.dto.DictValueResponse;
import org.mapstruct.Mapper;

import java.util.List;

/** 将共享字典查询结果映射为前端接口响应。 */
@Mapper(componentModel = "spring")
public interface DictWebConverter {

    List<DictValueResponse> toResponseList(List<DictValueDTO> values);
}
