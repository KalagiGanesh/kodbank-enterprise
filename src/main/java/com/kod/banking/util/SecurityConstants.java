package com.kod.banking.util;

public class SecurityConstants {
    public static final String JWT_SECRET_PROPERTY = "${jwt.secret}";
    public static final String JWT_EXPIRATION_PROPERTY = "${jwt.expiration}";
    public static final String JWT_COOKIE_NAME = "jwt_token";
    public static final long DEFAULT_JWT_EXPIRATION = 3600000; // 1 hour in milliseconds
    public static final long TOKEN_CLEANUP_INTERVAL = 300000; // 5 minutes in milliseconds
}