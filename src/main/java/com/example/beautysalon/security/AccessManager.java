package com.example.beautysalon.security;

import com.example.beautysalon.model.User;
import com.example.beautysalon.model.UserRole;

public class AccessManager {

    public boolean canManageEmployees(User user) {
        return user != null
                && user.getRole() == UserRole.ADMIN;
    }

    public boolean canManageServices(User user) {
        return user != null
                && user.getRole() == UserRole.ADMIN;
    }

    public boolean canViewSchedule(User user) {
        return user != null
                && (user.getRole() == UserRole.ADMIN
                || user.getRole() == UserRole.EMPLOYEE);
    }

    public boolean canViewServices(User user) {
        return user != null;
    }

    public void requireAdmin(User user) {

        if (!canManageEmployees(user)) {
            throw new SecurityException(
                    "Доступ запрещён: требуются права администратора"
            );
        }
    }
}
