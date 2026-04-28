package com.bharat.heritagehub.entity;

public enum ArticleStatus {
    PENDING,
    APPROVED,
    REJECTED;

    public String toFrontendValue() {
        return name().toLowerCase();
    }
}
