package ecommerce.authservice.repository;

import ecommerce.authservice.entity.RefreshToken;
import ecommerce.common.repository.BaseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends BaseRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByRefreshToken(String token);

    Void deleteByUserId(Long userId);
}