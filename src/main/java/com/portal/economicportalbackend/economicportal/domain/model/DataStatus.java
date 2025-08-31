package com.portal.economicportalbackend.economicportal.domain.model;

/**
 * 데이터 상태 열거형
 */
public enum DataStatus {
    
    AVAILABLE("사용가능"),
    NOT_AVAILABLE("사용불가"),
    ESTIMATED("추정치"),
    PRELIMINARY("잠정치"),
    REVISED("수정치"),
    SEASONAL_ADJUSTED("계절조정"),
    NOT_SEASONAL_ADJUSTED("비계절조정");

    private final String description;

    DataStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}