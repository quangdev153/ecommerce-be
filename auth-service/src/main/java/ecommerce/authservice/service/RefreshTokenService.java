package ecommerce.authservice.service;


import ecommerce.authservice.entity.User;
import ecommerce.authservice.entity.RefreshToken;
import ecommerce.authservice.repository.RefreshTokenRepository;
import ecommerce.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;


    @Transactional
    public RefreshToken createRefreshToken(User user){
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setRefreshToken(UUID.randomUUID().toString());
        refreshToken.setExpiresDate(Instant.now().plusSeconds(3600));
        refreshTokenRepository.save(refreshToken);
        return refreshToken;
    }


    @Transactional
    public RefreshToken verifyRefreshToken(RefreshToken refreshToken){
        if(refreshToken.getExpiresDate().isBefore(Instant.now())){
            refreshTokenRepository.delete(refreshToken);
            throw new BusinessException("refresh token expired");
        }
        return refreshToken;
    }

    Optional<RefreshToken> findByRefreshToken(String refreshToken){
        return refreshTokenRepository.findByRefreshToken(refreshToken);
    }

    @Transactional
    public Void deleteByUserId(Long userId){
        return refreshTokenRepository.deleteByUserId(userId);
    }
}
