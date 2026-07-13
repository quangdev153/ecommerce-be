package ecommerce.authservice.util;

import org.springframework.http.ResponseCookie;

public class CookieUtil {
    public static ResponseCookie responseCookie(String name, String value, Long maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .path("/")
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
    }

    public static ResponseCookie deleteCookie(String name, String value, Long maxAge) {
        return ResponseCookie.from(name,value)
                .httpOnly(true)
                .path("/")
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
    }
}
