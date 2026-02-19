package com.fbaron.user.core.model;

/**
 * Enumeration of valid user roles in the system.
 * Kept in the core domain to enforce role-based business rules at the service level.
 */
public enum UserRole {
    ADMIN,
    USER,
    GUEST
}
