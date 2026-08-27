package ecommerce.authservice.config;

import ecommerce.authservice.entity.*;
import ecommerce.authservice.repository.*;
import ecommerce.common.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@AllArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String @NonNull ... args) {
        try {
            log.info("Checking and initializing data...");
            Role role = roleRepository.findByRoleName("admin").orElseGet(() -> {
                log.info("Checking and create ADMIN role");
                Role newRole = new Role();
                newRole.setRoleName("admin");
                newRole.setDescription("Quản trị dữ liệu toàn hệ thống");
                newRole.setCode("ADMIN");
                return roleRepository.save(newRole);
            });

            roleRepository.findByRoleName("user").orElseGet(() -> {
                log.info("Checking and create USER role");
                Role newRole = new Role();
                newRole.setRoleName("user");
                newRole.setDescription("Khách hàng mua dùng bình thường");
                newRole.setCode("USER");
                return roleRepository.save(newRole);
            });

            roleRepository.findByRoleName("shop").orElseGet(() -> {
                log.info("Checking and create SHOP role");
                Role newRole = new Role();
                newRole.setRoleName("shop");
                newRole.setDescription("Quyền bán hàng các sản phẩm cho người dùng");
                newRole.setCode("SHOP");
                return roleRepository.save(newRole);
            });

            User adminUser = userRepository.findByUsername("admin").orElseGet(() -> {
                log.info("Checking and create USER account");
                User newUser = new User();
                newUser.setUsername("admin");
                newUser.setFullname("Admin");
                newUser.setStatus("Active");
                newUser.setEmail("admin@gmail.com");
                newUser.setPhone("0999999999");
                newUser.setGender("Male");
                return newUser;
            });
            adminUser.setPassword(passwordEncoder.encode("admin"));
            userRepository.save(adminUser);


            boolean hasAminRole = userRoleRepository.findByUserId(adminUser.getId()).stream().anyMatch(userRole -> {
                Role adminRoles = roleRepository.findById(userRole.getRoleId()).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
                return adminRoles.getCode().equalsIgnoreCase("admin");
            });

            if (!hasAminRole) {
                log.info("Assigning ADMIN role");
                UserRole userRole = UserRole.builder()
                        .userId(adminUser.getId())
                        .roleId(role.getId())
                        .build();
                userRoleRepository.save(userRole);
            }
            log.info("Default account admin is : username: admin/ password: admin");
        }catch (Exception e){
            log.error("Error while initializing data", e);
        }
    }
}
