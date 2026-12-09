package cn.studymachine.system.adapter.web;

import cn.studymachine.system.adapter.web.dto.DictValueResponse;
import cn.studymachine.system.api.dto.DictValueDTO;
import org.mapstruct.Mapper;

import java.util.List;

/** 将共享字典查询结果映射为前端接口响应。 */
@Mapper(componentModel = "spring")
public interface DictWebConverter {

    List<DictValueResponse> toResponseList(List<DictValueDTO> values);
}
