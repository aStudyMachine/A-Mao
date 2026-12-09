package cn.studymachine.system.application;

import cn.studymachine.system.application.converter.DictValueConverter;
import cn.studymachine.system.application.model.DictValueResult;
import cn.studymachine.system.domain.DictValueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 按字典键查询字典值的应用服务。 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class DictQueryService {

    private final DictValueRepository dictValueRepository;
    private final DictValueConverter dictValueConverter;

    /**
     * 按字典键查询字典值。
     *
     * @param dictKey 字典键
     * @return 字典值列表，键为空或无匹配项时返回空列表
     */
    public List<DictValueResult> listDictValues(String dictKey) {
        if (dictKey == null || dictKey.isBlank()) {
            return List.of();
        }
        return dictValueConverter.toResultList(dictValueRepository.findByDictKey(dictKey));
    }
}
