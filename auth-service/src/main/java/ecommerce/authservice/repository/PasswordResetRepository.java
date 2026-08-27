package ecommerce.authservice.repository;

import ecommerce.authservice.entity.PasswordReset;
import ecommerce.common.repository.BaseRepository;

import java.util.Optional;

public interface PasswordResetRepository extends BaseRepository<PasswordReset,Long> {
    void deleteByUserId(Long userId);
    Optional<PasswordReset> findByToken(String token);
}
