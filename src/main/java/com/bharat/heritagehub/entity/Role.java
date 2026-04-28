package com.bharat.heritagehub.entity;

public enum Role {
    ADMIN,
    ENTHUSIAST,
    CREATOR,
    GUIDE;

    public static Role fromFrontendValue(String value) {
        return Role.valueOf(value.toUpperCase());
    }

    public String toFrontendValue() {
        return name().toLowerCase();
    }
}
