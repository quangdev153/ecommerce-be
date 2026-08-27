package ecommerce.authservice.repository;

import ecommerce.authservice.entity.UserRole;
import ecommerce.common.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends BaseRepository<UserRole,Long> {

    List<UserRole> findByUserId(Long userId);
}
