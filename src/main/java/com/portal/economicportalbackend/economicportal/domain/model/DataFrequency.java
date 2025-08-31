package com.portal.economicportalbackend.economicportal.domain.model;

/**
 * 데이터 빈도 열거형
 */
public enum DataFrequency {
    
    DAILY("일별", "d"),
    WEEKLY("주별", "w"),
    MONTHLY("월별", "m"),
    QUARTERLY("분기별", "q"),
    ANNUAL("연별", "a"),
    REAL_TIME("실시간", "rt");

    private final String description;
    private final String code;

    DataFrequency(String description, String code) {
        this.description = description;
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }

    public static DataFrequency fromCode(String code) {
        for (DataFrequency frequency : values()) {
            if (frequency.code.equalsIgnoreCase(code)) {
                return frequency;
            }
        }
        throw new IllegalArgumentException("Unknown frequency code: " + code);
    }

    @Override
    public String toString() {
        return description;
    }
}