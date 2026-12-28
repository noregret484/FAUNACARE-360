package com.faunacare.faunacare360.security;

import com.faunacare.faunacare360.dao.UserDao;
import com.faunacare.faunacare360.exception.AuthenticationException;
import com.faunacare.faunacare360.model.Role;
import com.faunacare.faunacare360.model.User;
import com.faunacare.faunacare360.service.AdminService;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private final UserDao userDao = new UserDao();
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Map<String, Integer> failedAttemptsMap = new HashMap<>();

    public User authenticate(String username, String password, Role requiredRole) throws AuthenticationException {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            throw new AuthenticationException("Invalid credentials provided.");
        }

        String userKey = username.trim().toLowerCase();
        int attempts = failedAttemptsMap.getOrDefault(userKey, 0);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            throw new AuthenticationException("Account locked due to consecutive failed attempts. Contact Administrator.");
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.isActive()) {
            failedAttemptsMap.put(userKey, attempts + 1);
            throw new AuthenticationException("Invalid username or password.");
        }

        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            failedAttemptsMap.put(userKey, attempts + 1);
            throw new AuthenticationException("Invalid username or password.");
        }

        if (user.getRole() != requiredRole) {
            failedAttemptsMap.put(userKey, attempts + 1);
            throw new AuthenticationException("Account not authorized for the selected role interface.");
        }

        failedAttemptsMap.remove(userKey);
        userDao.updateLastLogin(user.getUserId());
        SessionManager.setCurrentUser(user);
        return user;
    }

    public boolean hasAnyAdmin() {
        return userDao.countActiveAdmins() > 0;
    }

    public void registerInitialAdmin(String username, String password, String fullName, String email) {
        if (hasAnyAdmin()) {
            throw new IllegalStateException("Initial setup already completed.");
        }
        AdminService.validateUsername(username);
        AdminService.validateName(fullName, "Full name");
        String hashed = PasswordHasher.hash(password);
        User admin = new User(0, username.trim(), hashed, fullName.trim(), email.trim(), Role.ADMINISTRATOR, true);
        userDao.createUser(admin);
    }
}
