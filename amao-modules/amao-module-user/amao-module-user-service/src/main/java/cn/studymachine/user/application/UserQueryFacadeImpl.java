package cn.studymachine.user.application;

import cn.studymachine.user.api.UserQueryFacade;
import cn.studymachine.user.api.dto.UserDTO;
import cn.studymachine.user.application.converter.UserConverter;
import cn.studymachine.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 按主键查询用户的跨域门面实现。 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserQueryFacadeImpl implements UserQueryFacade {

    private final UserRepository userRepository;
    private final UserConverter userConverter;

    @Override
    public UserDTO getById(Long id) {
        if (id == null) {
            return null;
        }
        return userConverter.toDTO(userRepository.findById(id));
    }
}
