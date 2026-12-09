package cn.studymachine.system.application;

import cn.studymachine.system.api.DictQueryFacade;
import cn.studymachine.system.api.dto.DictValueDTO;
import cn.studymachine.system.application.converter.DictValueConverter;
import cn.studymachine.system.domain.DictValueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 查询字典值的跨域门面实现。 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class DictQueryFacadeImpl implements DictQueryFacade {

    private final DictValueRepository dictValueRepository;
    private final DictValueConverter dictValueConverter;

    @Override
    public List<DictValueDTO> listDictValues(String dictKey) {
        if (dictKey == null || dictKey.isBlank()) {
            return List.of();
        }
        return dictValueConverter.toDTOList(dictValueRepository.findByDictKey(dictKey));
    }
}
