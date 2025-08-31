package com.portal.economicportalbackend.economicportal.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 경제 지표 도메인 엔티티
 * FRED API 및 Alpha Vantage API로부터 수집되는 경제 데이터를 표현
 */
public class EconomicIndicator {
    
    private final String seriesId;
    private final String title;
    private final String description;
    private final EconomicIndicatorType type;
    private final String units;
    private final DataFrequency frequency;
    private final LocalDateTime lastUpdated;
    private final DataSource source;
    private final boolean isActive;

    public EconomicIndicator(String seriesId, String title, String description, 
                            EconomicIndicatorType type, String units, 
                            DataFrequency frequency, LocalDateTime lastUpdated,
                            DataSource source, boolean isActive) {
        this.seriesId = validateSeriesId(seriesId);
        this.title = validateTitle(title);
        this.description = description;
        this.type = Objects.requireNonNull(type, "Type cannot be null");
        this.units = units;
        this.frequency = Objects.requireNonNull(frequency, "Frequency cannot be null");
        this.lastUpdated = lastUpdated;
        this.source = Objects.requireNonNull(source, "Source cannot be null");
        this.isActive = isActive;
    }

    private String validateSeriesId(String seriesId) {
        if (seriesId == null || seriesId.trim().isEmpty()) {
            throw new IllegalArgumentException("Series ID cannot be null or empty");
        }
        return seriesId.trim();
    }

    private String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        return title.trim();
    }

    // Getters
    public String getSeriesId() { return seriesId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public EconomicIndicatorType getType() { return type; }
    public String getUnits() { return units; }
    public DataFrequency getFrequency() { return frequency; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public DataSource getSource() { return source; }
    public boolean isActive() { return isActive; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EconomicIndicator that = (EconomicIndicator) o;
        return Objects.equals(seriesId, that.seriesId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seriesId);
    }

    @Override
    public String toString() {
        return "EconomicIndicator{" +
                "seriesId='" + seriesId + '\'' +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", source=" + source +
                '}';
    }
}