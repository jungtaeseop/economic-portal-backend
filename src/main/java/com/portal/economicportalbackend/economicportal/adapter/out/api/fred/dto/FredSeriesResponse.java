package com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * FRED API 시리즈 응답 DTO
 */
public class FredSeriesResponse {
    
    @JsonProperty("realtime_start")
    private String realtimeStart;
    
    @JsonProperty("realtime_end")
    private String realtimeEnd;
    
    @JsonProperty("seriess")
    private List<FredSeries> series;

    // Getters and Setters
    public String getRealtimeStart() { return realtimeStart; }
    public void setRealtimeStart(String realtimeStart) { this.realtimeStart = realtimeStart; }
    
    public String getRealtimeEnd() { return realtimeEnd; }
    public void setRealtimeEnd(String realtimeEnd) { this.realtimeEnd = realtimeEnd; }
    
    public List<FredSeries> getSeries() { return series; }
    public void setSeries(List<FredSeries> series) { this.series = series; }

    public static class FredSeries {
        
        private String id;
        private String title;
        
        @JsonProperty("observation_start")
        private String observationStart;
        
        @JsonProperty("observation_end")
        private String observationEnd;
        
        private String frequency;
        
        @JsonProperty("frequency_short")
        private String frequencyShort;
        
        private String units;
        
        @JsonProperty("units_short")
        private String unitsShort;
        
        @JsonProperty("seasonal_adjustment")
        private String seasonalAdjustment;
        
        @JsonProperty("seasonal_adjustment_short")
        private String seasonalAdjustmentShort;
        
        @JsonProperty("last_updated")
        private String lastUpdated;
        
        private Integer popularity;
        private String notes;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getObservationStart() { return observationStart; }
        public void setObservationStart(String observationStart) { this.observationStart = observationStart; }
        
        public String getObservationEnd() { return observationEnd; }
        public void setObservationEnd(String observationEnd) { this.observationEnd = observationEnd; }
        
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        
        public String getFrequencyShort() { return frequencyShort; }
        public void setFrequencyShort(String frequencyShort) { this.frequencyShort = frequencyShort; }
        
        public String getUnits() { return units; }
        public void setUnits(String units) { this.units = units; }
        
        public String getUnitsShort() { return unitsShort; }
        public void setUnitsShort(String unitsShort) { this.unitsShort = unitsShort; }
        
        public String getSeasonalAdjustment() { return seasonalAdjustment; }
        public void setSeasonalAdjustment(String seasonalAdjustment) { this.seasonalAdjustment = seasonalAdjustment; }
        
        public String getSeasonalAdjustmentShort() { return seasonalAdjustmentShort; }
        public void setSeasonalAdjustmentShort(String seasonalAdjustmentShort) { this.seasonalAdjustmentShort = seasonalAdjustmentShort; }
        
        public String getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
        
        public Integer getPopularity() { return popularity; }
        public void setPopularity(Integer popularity) { this.popularity = popularity; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}