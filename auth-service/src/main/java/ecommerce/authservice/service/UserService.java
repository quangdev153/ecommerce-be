package ecommerce.authservice.service;


import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.entity.User;
import ecommerce.authservice.mapper.UserMapper;
import ecommerce.authservice.repository.UserRepository;
import ecommerce.common.security.JWTUtil;
import ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final JWTUtil jwtUtil;



    @Transactional
    public UserDTO getUser(String token){
        Long userId = jwtUtil.extractUserId(token);
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user-not-found"));
        UserDTO response = userMapper.toDto(user);
        response.setPassword(null);
        return response;
    }

}
