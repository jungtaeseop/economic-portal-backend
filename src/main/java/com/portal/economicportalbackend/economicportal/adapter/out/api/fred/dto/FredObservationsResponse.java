package com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * FRED API 관측값 응답 DTO
 */
public class FredObservationsResponse {
    
    @JsonProperty("realtime_start")
    private String realtimeStart;
    
    @JsonProperty("realtime_end")
    private String realtimeEnd;
    
    @JsonProperty("observation_start")
    private String observationStart;
    
    @JsonProperty("observation_end")
    private String observationEnd;
    
    private String units;
    
    @JsonProperty("output_type")
    private Integer outputType;
    
    @JsonProperty("file_type")
    private String fileType;
    
    @JsonProperty("order_by")
    private String orderBy;
    
    @JsonProperty("sort_order")
    private String sortOrder;
    
    private Integer count;
    private Integer offset;
    private Integer limit;
    
    private List<FredObservation> observations;

    // Getters and Setters
    public String getRealtimeStart() { return realtimeStart; }
    public void setRealtimeStart(String realtimeStart) { this.realtimeStart = realtimeStart; }
    
    public String getRealtimeEnd() { return realtimeEnd; }
    public void setRealtimeEnd(String realtimeEnd) { this.realtimeEnd = realtimeEnd; }
    
    public String getObservationStart() { return observationStart; }
    public void setObservationStart(String observationStart) { this.observationStart = observationStart; }
    
    public String getObservationEnd() { return observationEnd; }
    public void setObservationEnd(String observationEnd) { this.observationEnd = observationEnd; }
    
    public String getUnits() { return units; }
    public void setUnits(String units) { this.units = units; }
    
    public Integer getOutputType() { return outputType; }
    public void setOutputType(Integer outputType) { this.outputType = outputType; }
    
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    
    public String getOrderBy() { return orderBy; }
    public void setOrderBy(String orderBy) { this.orderBy = orderBy; }
    
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }
    
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
    
    public Integer getOffset() { return offset; }
    public void setOffset(Integer offset) { this.offset = offset; }
    
    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
    
    public List<FredObservation> getObservations() { return observations; }
    public void setObservations(List<FredObservation> observations) { this.observations = observations; }

    public static class FredObservation {
        
        @JsonProperty("realtime_start")
        private String realtimeStart;
        
        @JsonProperty("realtime_end")
        private String realtimeEnd;
        
        private String date;
        private String value;

        // Getters and Setters
        public String getRealtimeStart() { return realtimeStart; }
        public void setRealtimeStart(String realtimeStart) { this.realtimeStart = realtimeStart; }
        
        public String getRealtimeEnd() { return realtimeEnd; }
        public void setRealtimeEnd(String realtimeEnd) { this.realtimeEnd = realtimeEnd; }
        
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }
}