package com.company.travel.web;

import com.company.travel.domain.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class HeaderAuth {
    public static final String USER_ID = "X-User-Id";
    public static final String USER_ROLE = "X-User-Role";

    public static long requireUserId(String idHeader) {
        try {
            return Long.parseLong(idHeader);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Не задан корректный заголовок " + USER_ID);
        }
    }

    public static void requireRole(String roleHeader, UserRole required) {
        try {
            UserRole role = UserRole.valueOf(roleHeader);
            if (role != required) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Требуется роль " + required);
            }
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Не задан корректный заголовок " + USER_ROLE);
        }
    }
}
