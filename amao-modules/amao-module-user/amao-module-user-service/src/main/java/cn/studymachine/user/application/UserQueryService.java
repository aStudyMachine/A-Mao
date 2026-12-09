package cn.studymachine.user.application;

import cn.studymachine.user.application.converter.UserConverter;
import cn.studymachine.user.application.model.UserSummary;
import cn.studymachine.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 在用户域内按主键查询账号摘要。 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserQueryService {

    private final UserRepository userRepository;
    private final UserConverter userConverter;

    /** 返回账号摘要，主键为空或账号不存在时返回 null。 */
    public UserSummary getById(Long id) {
        if (id == null) {
            return null;
        }
        return userConverter.toSummary(userRepository.findById(id));
    }
}
