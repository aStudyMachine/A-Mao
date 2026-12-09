package cn.studymachine.system.application.converter;

import cn.studymachine.system.application.model.DictValueResult;
import cn.studymachine.system.domain.DictValue;
import org.mapstruct.Mapper;

import java.util.List;

/** 将领域字典值转换为应用层查询结果。 */
@Mapper(componentModel = "spring")
public interface DictValueConverter {

    List<DictValueResult> toResultList(List<DictValue> values);
}
