package ecommerce.authservice.repository;

import ecommerce.authservice.entity.Role;
import ecommerce.common.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends BaseRepository<Role,Long> {
    Optional<Role> findByRoleName(String roleName);
}
