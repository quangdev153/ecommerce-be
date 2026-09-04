package ecommerce.apigateway.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;


@Configuration
public class RateLimiterConfig {

    @Bean
    public Function<HttpServletRequest,String> userKeyFunction(){
        return request -> {
            String userId = request.getHeader("X-User-Id");
            if(userId != null && !userId.isEmpty()){
                return userId;
            }
            String ip = request.getRemoteAddr();
            return (ip!=null) ? ip : "anonymous";
        };
    }

}
