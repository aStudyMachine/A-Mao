package cn.studymachine.system.infrastructure.persistence;

import cn.studymachine.system.domain.DictValue;
import cn.studymachine.system.domain.DictValueRepository;
import cn.studymachine.system.infrastructure.persistence.converter.DictValueDOConverter;
import cn.studymachine.system.infrastructure.persistence.mapper.SysDictValueMapper;
import cn.studymachine.system.infrastructure.persistence.dataobject.SysDictValueDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 在数据库侧按字典键过滤，再转换为领域字典值。 */
@Repository
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class MybatisDictValueRepository implements DictValueRepository {

    private final SysDictValueMapper sysDictValueMapper;
    private final DictValueDOConverter dictValueDOConverter;

    @Override
    public List<DictValue> findByDictKey(String dictKey) {
        List<SysDictValueDO> models = sysDictValueMapper.selectList(
                new LambdaQueryWrapper<SysDictValueDO>().eq(SysDictValueDO::getDictKey, dictKey));
        return dictValueDOConverter.toDomainList(models);
    }
}
