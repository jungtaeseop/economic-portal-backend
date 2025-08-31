package com.portal.economicportalbackend.economicportal.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * 경제 데이터 포인트 도메인 엔티티
 * 특정 날짜의 경제 지표 값을 표현
 */
public class EconomicData {
    
    private final String seriesId;
    private final LocalDate date;
    private final BigDecimal value;
    private final DataStatus status;
    private final String notes;

    public EconomicData(String seriesId, LocalDate date, BigDecimal value, 
                       DataStatus status, String notes) {
        this.seriesId = validateSeriesId(seriesId);
        this.date = Objects.requireNonNull(date, "Date cannot be null");
        this.value = value; // null 허용 (데이터가 없는 경우)
        this.status = Objects.requireNonNull(status, "Status cannot be null");
        this.notes = notes;
    }

    private String validateSeriesId(String seriesId) {
        if (seriesId == null || seriesId.trim().isEmpty()) {
            throw new IllegalArgumentException("Series ID cannot be null or empty");
        }
        return seriesId.trim();
    }

    public boolean hasValue() {
        return value != null && status == DataStatus.AVAILABLE;
    }

    public boolean isEstimated() {
        return status == DataStatus.ESTIMATED;
    }

    public boolean isRevised() {
        return status == DataStatus.REVISED;
    }

    // Getters
    public String getSeriesId() { return seriesId; }
    public LocalDate getDate() { return date; }
    public BigDecimal getValue() { return value; }
    public DataStatus getStatus() { return status; }
    public String getNotes() { return notes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EconomicData that = (EconomicData) o;
        return Objects.equals(seriesId, that.seriesId) && 
               Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seriesId, date);
    }

    @Override
    public String toString() {
        return "EconomicData{" +
                "seriesId='" + seriesId + '\'' +
                ", date=" + date +
                ", value=" + value +
                ", status=" + status +
                '}';
    }
}