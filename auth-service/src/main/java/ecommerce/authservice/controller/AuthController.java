package ecommerce.authservice.controller;


import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.dto.AuthDTO;
import ecommerce.authservice.service.AuthService;
import ecommerce.authservice.service.UserService;
import ecommerce.authservice.util.CookieUtil;
import ecommerce.common.dto.ApiResponse;
import ecommerce.common.exception.BusinessException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDTO>> login (@RequestBody UserDTO request){
        AuthDTO data = authService.login(request);
        ResponseCookie accessToken = CookieUtil.responseCookie("Qshop_token",data.getAccess_token(),60L*5);
        ResponseCookie refresToken = CookieUtil.responseCookie("Qshop_refresh_token",data.getRefresh_token(),60L*60*24*30);
        data.setAccess_token(null);
        data.setRefresh_token(null);
         ApiResponse<AuthDTO> response =ApiResponse.success(data,"login-success");
         return ResponseEntity.ok()
                 .header(HttpHeaders.SET_COOKIE,accessToken.toString())
                 .header(HttpHeaders.SET_COOKIE,refresToken.toString())
                 .body(response);

    }

    @PostMapping("/register")
    public ApiResponse<Void>register (@RequestBody UserDTO request ){
        authService.register(request);
        return ApiResponse.success(null,"register-success");
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>>logout(@CookieValue(name="Qshop_refresh_token") String refreshtoken){
        if(refreshtoken!=null){
            authService.logout(refreshtoken);
        }
        ResponseCookie accessToken = CookieUtil.responseCookie("Qshop_token",null,0L);
        ResponseCookie responseCookie = CookieUtil.responseCookie("Qshop_refresh_token",null,0L);

        ApiResponse<Void> response= ApiResponse.success(null,"logout-success");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,accessToken.toString())
                .header(HttpHeaders.SET_COOKIE,responseCookie.toString())
                .body(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthDTO>>refreshToken(@CookieValue("Qshop_refresh_token") String refreshtoken){
        if(refreshtoken!=null){
            AuthDTO data=authService.refreshToken(refreshtoken);
            ResponseCookie accessToken = CookieUtil.responseCookie("Qshop_token",data.getAccess_token(),60L*5);
            ResponseCookie refreshToken = CookieUtil.responseCookie("Qshop_refresh_token",data.getRefresh_token(),60L*60*24*30);
            data.setAccess_token(null);
            data.setRefresh_token(null);
            ApiResponse<AuthDTO> response= ApiResponse.success(data,"refresh-token-success");
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE,accessToken.toString())
                    .header(HttpHeaders.SET_COOKIE,refreshToken.toString())
                    .body(response);
        }
        throw new BusinessException("refresh-token-invalid");
    }

    @GetMapping("/me")
    public ApiResponse<UserDTO> getUser(HttpServletRequest request) {
        String token = null;
        String authHeader = request.getHeader("Authorization");
        if(authHeader != null  && authHeader.startsWith("Bearer ")){
            token = authHeader.substring(7);
        } else if (request.getCookies() != null) {
            for(Cookie cookie : request.getCookies()){
                if("Qshop_token".equals(cookie.getName())){
                    token = cookie.getValue();
                    break;
                }
            }
        }

        return ApiResponse.success(userService.getUser(token),"get-user-success");

    }


}
