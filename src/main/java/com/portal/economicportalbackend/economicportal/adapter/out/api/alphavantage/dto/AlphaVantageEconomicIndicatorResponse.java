package com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Alpha Vantage API 경제 지표 응답 DTO
 */
public class AlphaVantageEconomicIndicatorResponse {

    private String name;
    private String interval;
    private String unit;
    
    @JsonProperty("data")
    private List<EconomicIndicatorData> data;

    // 에러 메시지
    @JsonProperty("Error Message")
    private String errorMessage;

    @JsonProperty("Note")
    private String note;

    // 동적 필드 처리
    private Map<String, Object> additionalProperties = new LinkedHashMap<>();

    @JsonAnySetter
    public void setAdditionalProperty(String key, Object value) {
        this.additionalProperties.put(key, value);
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInterval() { return interval; }
    public void setInterval(String interval) { this.interval = interval; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public List<EconomicIndicatorData> getData() { return data; }
    public void setData(List<EconomicIndicatorData> data) { this.data = data; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Map<String, Object> getAdditionalProperties() { return additionalProperties; }

    public static class EconomicIndicatorData {
        private String date;
        private String value;

        // Getters and Setters
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }

        @Override
        public String toString() {
            return "EconomicIndicatorData{" +
                    "date='" + date + '\'' +
                    ", value='" + value + '\'' +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "AlphaVantageEconomicIndicatorResponse{" +
                "name='" + name + '\'' +
                ", interval='" + interval + '\'' +
                ", unit='" + unit + '\'' +
                ", dataSize=" + (data != null ? data.size() : 0) +
                '}';
    }
}