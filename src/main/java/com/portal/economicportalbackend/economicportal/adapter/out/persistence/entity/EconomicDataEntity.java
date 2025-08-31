package com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity;

import com.portal.economicportalbackend.economicportal.domain.model.DataStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 경제 데이터 JPA 엔티티
 */
@Entity
@Table(name = "economic_data", 
       indexes = {
           @Index(name = "idx_series_id", columnList = "series_id"),
           @Index(name = "idx_series_date", columnList = "series_id, date"),
           @Index(name = "idx_date", columnList = "date")
       })
public class EconomicDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "series_id", nullable = false, length = 50)
    private String seriesId;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "value", precision = 20, scale = 6)
    private BigDecimal value;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private DataStatus status;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 기본 생성자
    public EconomicDataEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // 생성자
    public EconomicDataEntity(String seriesId, LocalDate date, BigDecimal value, 
                             DataStatus status, String notes) {
        this();
        this.seriesId = seriesId;
        this.date = date;
        this.value = value;
        this.status = status;
        this.notes = notes;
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

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }

    public DataStatus getStatus() { return status; }
    public void setStatus(DataStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}