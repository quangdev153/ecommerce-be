package ecommerce.authservice.repository;


import ecommerce.authservice.entity.User;
import ecommerce.common.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends BaseRepository<User,Long> {
    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);
    Boolean existsByPhone(String phone);

    List<User> findByIdIn(List<Long> ids);

    Optional<User> findByUsername(String username);
}
