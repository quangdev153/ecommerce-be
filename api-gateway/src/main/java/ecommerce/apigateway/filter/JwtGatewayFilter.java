package ecommerce.apigateway.filter;

import ecommerce.common.security.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtGatewayFilter extends OncePerRequestFilter {


    private final JWTUtil jwtUtil;

    public final List<String> publicApi = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/products",
            "/api/chat/ws/websocket",
            "/api/notification/ws/websocket"
            );

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException{
    String path = request.getRequestURI();

    Boolean isPublicApi = publicApi.stream().anyMatch(path::startsWith);
    String token ="";
    if(isPublicApi){
        filterChain.doFilter(request,response);
        return;
    }

    String authHeader = request.getHeader("Authorization");
    if(authHeader != null && authHeader.startsWith("Bearer ")){
        token = authHeader.substring(7);
    }
    else{
        response.setStatus(401);
        response.getWriter().println("Missing Authorization Header");
        return;
    }

    if(!jwtUtil.isTokenValid(token) ){
        response.setStatus(401);
        response.getWriter().println("Token khon ton tai hoac het han");
        log.error("Token khon ton tai hoac het han");
        return;
    }

    Long userId = jwtUtil.extractUserId(token);

        HttpServletRequestWrapper httpRequestWrapper = new HttpServletRequestWrapper(request){
            @Override
            public String getHeader(String name) {
                if("X-User-Id".equalsIgnoreCase(name)){
                    return String.valueOf(userId);
                }
                return super.getHeader(name);
            }


            @Override
            public Enumeration<String> getHeaders(String name){
                if("X-User-Id".equalsIgnoreCase(name)){
                    return Collections.enumeration(Collections.singletonList(String.valueOf(userId)));
                }
                return super.getHeaders(name);
            }

            @Override
            public Enumeration<String> getHeaderNames(){
                List<String>names = Collections.list(super.getHeaderNames());
                names.add("X-User-Id");
                return Collections.enumeration(names);
            }

        };

        filterChain.doFilter(httpRequestWrapper,response);

    }




}
