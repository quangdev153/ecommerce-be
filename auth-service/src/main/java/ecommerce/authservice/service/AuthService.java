package ecommerce.authservice.service;


import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.entity.User;
import com.example.userservice.repository.UserRepository;
import ecommerce.authservice.dto.AuthDTO;
import ecommerce.authservice.entity.RefreshToken;
import ecommerce.authservice.repository.RefreshTokenRepository;
import ecommerce.common.security.JWTUtil;
import ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JWTUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthDTO login(UserDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(() -> new ResourceNotFoundException("User-not-found"));

        String token = jwtUtil.generateToken(user.getId(),user.getEmail());

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return AuthDTO.builder()
                .access_token(token)
                .refresh_token(refreshToken.getRefreshToken())
                .build();
    }


    public void register(UserDTO request) {
        if(userRepository.existsByEmail(request.getEmail())){
            throw new ResourceNotFoundException("User-exitst");
        }

        if(request.getPhone() != null && userRepository.existsByPhone(request.getPhone())){
            throw new ResourceNotFoundException("User-exitst");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAvatar(null);
        user.setGender("OTHER");
        user.setStatus("ACTIVE");
        user.setUsername(null);
        user.setFullname(request.getFullname());
        userRepository.save(user);
    }


    public AuthDTO refreshToken(String refreshToken) {
        RefreshToken refreshToken1= refreshTokenRepository.findByRefreshToken(refreshToken).orElseThrow(() -> new ResourceNotFoundException("RefreshToken-not-found"));
        refreshTokenService.verifyRefreshToken(refreshToken1);

        User user = userRepository.findById(refreshToken1.getUserId()).orElseThrow(() -> new ResourceNotFoundException("User-not-found"));
        String newToken = jwtUtil.generateToken(user.getId(),user.getEmail());
        
        refreshTokenRepository.delete(refreshToken1);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);
        
        return AuthDTO.builder()
                .access_token(newToken)
                .refresh_token(newRefreshToken.getRefreshToken())
                .build();

    }

    public void logout(String refreshToken) {
        RefreshToken refreshToken1= refreshTokenRepository.findByRefreshToken(refreshToken).orElseThrow(() -> new ResourceNotFoundException("RefreshToken-not-found"));
        refreshTokenRepository.delete(refreshToken1);
    }




}
