package com.bidforsure.tools.validations;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.users.models.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthUtil {
    private AuthUtil() {
    }
    public static User getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof User user)) {
            throw new IllegalArgumentException(AppConstant.USER_SESSION_EXPIRED);
        }
        return user;
    }
    /**
     * Return logged-in user id
     */
    public static Long getUserId() {
        return getUser().getUserId();
    }
    /**
     * Return logged-in user or null
     */
    public static User getUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof User user) {
            return user;
        }
        return null;
    }
    /**
     * Return user id or guest id
     */
    public static Long getUserIdOrGuest() {
        User user = getUserOrNull();
        return user != null ? user.getUserId() : 0L;
    }
    /**
     * Return true if user is logged in
     */
    public static boolean isLoggedIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof User;
    }
}
