package ecommerce.authservice;

import net.devh.boot.grpc.server.autoconfigure.GrpcServerSecurityAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
    scanBasePackages = {"ecommerce.authservice", "ecommerce.common"},
    exclude = {GrpcServerSecurityAutoConfiguration.class}
)
@EnableJpaRepositories(basePackages = {"ecommerce.authservice.repository", "ecommerce.common.repository"})
@EntityScan(basePackages = {"ecommerce.authservice.entity", "com.example.userservice.entity", "ecommerce.common.entity"})
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

}
