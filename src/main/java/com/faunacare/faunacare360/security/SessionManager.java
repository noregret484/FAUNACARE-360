package com.faunacare.faunacare360.security;

import com.faunacare.faunacare360.exception.UnauthorizedException;
import com.faunacare.faunacare360.model.Role;
import com.faunacare.faunacare360.model.User;

public final class SessionManager {
    private static User currentUser = null;

    private SessionManager() {}

    public static synchronized void setCurrentUser(User user) {
        currentUser = user;
    }

    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    public static synchronized boolean isAuthenticated() {
        return currentUser != null;
    }

    public static synchronized void clearSession() {
        currentUser = null;
    }

    public static synchronized void assertRole(Role requiredRole) {
        if (currentUser == null) {
            throw new UnauthorizedException("Session expired or unauthenticated. Please log in.");
        }
        if (currentUser.getRole() != requiredRole) {
            throw new UnauthorizedException("Access Denied: Requires " + requiredRole.name() + " privileges.");
        }
    }
}   