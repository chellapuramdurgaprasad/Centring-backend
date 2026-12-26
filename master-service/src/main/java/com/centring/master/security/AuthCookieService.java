
package com.centring.master.security;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AuthCookieService {

    private static final String ACCESS_TOKEN = "accessToken";
    private static final String REFRESH_TOKEN = "refreshToken";

    private static final String ACCESS_PATH = "/";
    private static final String REFRESH_PATH = "/api/v1/masters/auth";

    private static final Duration REFRESH_TOKEN_MAX_AGE =
            Duration.ofDays(7);

    public void setAuthCookies(
            HttpServletResponse response,
            String accessToken,
            String refreshToken,
            long accessTokenExpiresIn) {

        ResponseCookie accessCookie = buildCookie(
                ACCESS_TOKEN,
                accessToken,
                ACCESS_PATH,
                Duration.ofSeconds(accessTokenExpiresIn)
        );

        ResponseCookie refreshCookie = buildCookie(
                REFRESH_TOKEN,
                refreshToken,
                REFRESH_PATH,
                REFRESH_TOKEN_MAX_AGE
        );

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                accessCookie.toString()
        );

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie.toString()
        );

    }

    public void clearAuthCookies(HttpServletResponse response) {

        ResponseCookie accessCookie = buildCookie(
                ACCESS_TOKEN, "", ACCESS_PATH, Duration.ZERO
        );

        ResponseCookie refreshCookie = buildCookie(
                REFRESH_TOKEN, "", REFRESH_PATH, Duration.ZERO
        );

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                accessCookie.toString()
        );

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie.toString()
        );
    }

    private ResponseCookie buildCookie(
            String name,
            String value,
            String path,
            Duration maxAge) {

        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(false)
                .path(path)
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
    }
}
