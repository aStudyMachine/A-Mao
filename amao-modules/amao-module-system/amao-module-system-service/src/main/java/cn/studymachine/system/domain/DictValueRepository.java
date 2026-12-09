package cn.studymachine.system.domain;

import java.util.List;

/** 按字典键查询字典值的端口，无匹配项时返回空列表。 */
public interface DictValueRepository {

    List<DictValue> findByDictKey(String dictKey);
}
