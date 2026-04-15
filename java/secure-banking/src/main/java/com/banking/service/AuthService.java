package com.banking.service;

import java.util.Optional;

import com.banking.dao.UserDao;
import com.banking.model.User;
import com.banking.security.PasswordUtil;
import com.banking.security.SessionManager;
import com.banking.util.Constants;

public class AuthService {

    private final UserDao userDao = new UserDao();

    public enum LoginResult {
        SUCCESS, INVALID_CREDENTIALS, ACCOUNT_LOCKED, USER_NOT_FOUND
    }

    public boolean register(String fullName, String email, String password) {
        Optional<User> existing = userDao.findByEmail(email);
        if (existing.isPresent()) {
            System.err.println("Email already registered.");
            return false;
        }
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setRole(Constants.USER_ROLE);
        return userDao.createUser(user);
    }

    public LoginResult login(String email, String password) {
        Optional<User> optional = userDao.findByEmail(email);

        if (optional.isEmpty()) {
            return LoginResult.USER_NOT_FOUND;
        }

        User user = optional.get();

        if (user.isLocked()) {
            return LoginResult.ACCOUNT_LOCKED;
        }

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            int attempts = user.getFailedAttempts() + 1;
            userDao.updateFailedAttempts(user.getId(), attempts);
            if (attempts >= Constants.MAX_FAILED_ATTEMPTS) {
                userDao.lockUser(user.getId());
            }
            return LoginResult.INVALID_CREDENTIALS;
        }

        // Successful login — reset failed attempts and start session
        userDao.resetFailedAttempts(user.getId());
        SessionManager.getInstance().login(user);
        return LoginResult.SUCCESS;
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }
}