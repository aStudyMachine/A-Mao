package cn.studymachine.system.application.converter;

import cn.studymachine.system.api.dto.DictValueDTO;
import cn.studymachine.system.domain.DictValue;
import org.mapstruct.Mapper;

import java.util.List;

/** 将领域字典值转换为跨域查询结果。 */
@Mapper(componentModel = "spring")
public interface DictValueConverter {

    List<DictValueDTO> toDTOList(List<DictValue> values);
}
