package com.warranty.entity.model;

public enum UserRole {
    NORMAL_USER("NORMAL_USER", 15, false),
    PREMIUM_USER("PREMIUM_USER", Integer.MAX_VALUE, true);

    private final String roleName;
    private final int maxEntries;
    private final boolean hasOcrAccess;

    UserRole(String roleName, int maxEntries, boolean hasOcrAccess) {
        this.roleName = roleName;
        this.maxEntries = maxEntries;
        this.hasOcrAccess = hasOcrAccess;
    }

    public String getRoleName() {
        return roleName;
    }

    public int getMaxEntries() {
        return maxEntries;
    }

    public boolean hasOcrAccess() {
        return hasOcrAccess;
    }

    public static UserRole fromString(String roleName) {
        for (UserRole role : values()) {
            if (role.roleName.equals(roleName)) {
                return role;
            }
        }
        return NORMAL_USER; // Default to normal user
    }
}
