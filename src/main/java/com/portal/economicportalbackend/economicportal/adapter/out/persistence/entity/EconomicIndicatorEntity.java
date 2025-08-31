package com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity;

import com.portal.economicportalbackend.economicportal.domain.model.DataFrequency;
import com.portal.economicportalbackend.economicportal.domain.model.DataSource;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicatorType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 경제 지표 JPA 엔티티
 */
@Entity
@Table(name = "economic_indicator",
       indexes = {
           @Index(name = "idx_series_id", columnList = "series_id", unique = true),
           @Index(name = "idx_type", columnList = "type"),
           @Index(name = "idx_source", columnList = "source"),
           @Index(name = "idx_active", columnList = "is_active")
       })
public class EconomicIndicatorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "series_id", nullable = false, unique = true, length = 50)
    private String seriesId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private EconomicIndicatorType type;

    @Column(name = "units", length = 100)
    private String units;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 20)
    private DataFrequency frequency;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private DataSource source;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 기본 생성자
    public EconomicIndicatorEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isActive = true;
    }

    // 생성자
    public EconomicIndicatorEntity(String seriesId, String title, String description,
                                  EconomicIndicatorType type, String units, DataFrequency frequency,
                                  LocalDateTime lastUpdated, DataSource source, boolean isActive) {
        this();
        this.seriesId = seriesId;
        this.title = title;
        this.description = description;
        this.type = type;
        this.units = units;
        this.frequency = frequency;
        this.lastUpdated = lastUpdated;
        this.source = source;
        this.isActive = isActive;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSeriesId() { return seriesId; }
    public void setSeriesId(String seriesId) { this.seriesId = seriesId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public EconomicIndicatorType getType() { return type; }
    public void setType(EconomicIndicatorType type) { this.type = type; }

    public String getUnits() { return units; }
    public void setUnits(String units) { this.units = units; }

    public DataFrequency getFrequency() { return frequency; }
    public void setFrequency(DataFrequency frequency) { this.frequency = frequency; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public DataSource getSource() { return source; }
    public void setSource(DataSource source) { this.source = source; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}