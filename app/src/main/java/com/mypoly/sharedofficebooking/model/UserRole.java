package com.mypoly.sharedofficebooking.model;

public enum UserRole {
    MANAGER("manager"),
    EMPLOYEE("employee");

    private final String apiValue;

    UserRole(String apiValue) {
        this.apiValue = apiValue;
    }

    public String toApiValue() {
        return apiValue;
    }

    public static UserRole fromApiValue(String rawRole) {
        if (rawRole != null) {
            String normalized = rawRole.trim().toLowerCase();
            if (normalized.equals("manager") || normalized.equals("admin") || normalized.equals("staff")) {
                return MANAGER;
            }
        }
        return EMPLOYEE;
    }
}