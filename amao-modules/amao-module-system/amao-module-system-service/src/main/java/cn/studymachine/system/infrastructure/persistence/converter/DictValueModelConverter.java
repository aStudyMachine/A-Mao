package cn.studymachine.system.infrastructure.persistence.converter;

import cn.studymachine.system.domain.DictValue;
import cn.studymachine.system.infrastructure.persistence.model.SysDictValueModel;
import org.mapstruct.Mapper;

import java.util.List;

/** 将持久化查询结果映射成领域字典值。 */
@Mapper(componentModel = "spring")
public interface DictValueModelConverter {

    List<DictValue> toDomainList(List<SysDictValueModel> models);
}
