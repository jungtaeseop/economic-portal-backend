package com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Alpha Vantage API 시계열 응답 DTO (주식 데이터)
 */
public class AlphaVantageTimeSeriesResponse {

    @JsonProperty("Meta Data")
    private MetaData metaData;

    // 시계열 데이터는 동적 키를 가지므로 Map으로 처리
    private Map<String, Map<String, TimeSeriesData>> timeSeriesData = new LinkedHashMap<>();

    // 에러 메시지 (API 한도 초과 등)
    @JsonProperty("Error Message")
    private String errorMessage;

    @JsonProperty("Note")
    private String note;

    @JsonProperty("Information")
    private String information;

    // 추가 필드들을 위한 Map
    private Map<String, Object> additionalProperties = new LinkedHashMap<>();

    @JsonAnySetter
    public void setAdditionalProperty(String key, Object value) {
        // Information 필드가 문자열일 때 (API 제한 메시지)
        if ("Information".equals(key) && value instanceof String) {
            this.information = (String) value;
            return;
        }
        
        // Time Series 데이터인 경우
        if (key.contains("Time Series") && value instanceof Map) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> timeSeriesMap = (Map<String, Object>) value;
                Map<String, TimeSeriesData> convertedData = new LinkedHashMap<>();
                
                for (Map.Entry<String, Object> entry : timeSeriesMap.entrySet()) {
                    if (entry.getValue() instanceof Map) {
                        // TimeSeriesData로 변환 시도
                        convertedData.put(entry.getKey(), convertToTimeSeriesData((Map<String, Object>) entry.getValue()));
                    }
                }
                this.timeSeriesData.put(key, convertedData);
            } catch (Exception e) {
                // 변환 실패 시 additionalProperties에 저장
                this.additionalProperties.put(key, value);
            }
        } else {
            this.additionalProperties.put(key, value);
        }
    }

    @SuppressWarnings("unchecked")
    private TimeSeriesData convertToTimeSeriesData(Map<String, Object> map) {
        TimeSeriesData data = new TimeSeriesData();
        data.setOpen((String) map.get("1. open"));
        data.setHigh((String) map.get("2. high"));
        data.setLow((String) map.get("3. low"));
        data.setClose((String) map.get("4. close"));
        data.setVolume((String) map.get("5. volume"));
        return data;
    }

    // Getters and Setters
    public MetaData getMetaData() { return metaData; }
    public void setMetaData(MetaData metaData) { this.metaData = metaData; }

    public Map<String, Map<String, TimeSeriesData>> getTimeSeriesData() { return timeSeriesData; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getInformation() { return information; }
    public void setInformation(String information) { this.information = information; }

    public Map<String, Object> getAdditionalProperties() { return additionalProperties; }

    /**
     * 첫 번째 시계열 데이터 반환 (일반적으로 하나만 있음)
     */
    public Map<String, TimeSeriesData> getFirstTimeSeries() {
        return timeSeriesData.values().stream().findFirst().orElse(new LinkedHashMap<>());
    }

    public static class MetaData {
        @JsonProperty("1. Information")
        private String information;

        @JsonProperty("2. Symbol")
        private String symbol;

        @JsonProperty("3. Last Refreshed")
        private String lastRefreshed;

        @JsonProperty("4. Output Size")
        private String outputSize;

        @JsonProperty("5. Time Zone")
        private String timeZone;

        // Getters and Setters
        public String getInformation() { return information; }
        public void setInformation(String information) { this.information = information; }

        public String getSymbol() { return symbol; }
        public void setSymbol(String symbol) { this.symbol = symbol; }

        public String getLastRefreshed() { return lastRefreshed; }
        public void setLastRefreshed(String lastRefreshed) { this.lastRefreshed = lastRefreshed; }

        public String getOutputSize() { return outputSize; }
        public void setOutputSize(String outputSize) { this.outputSize = outputSize; }

        public String getTimeZone() { return timeZone; }
        public void setTimeZone(String timeZone) { this.timeZone = timeZone; }
    }

    public static class TimeSeriesData {
        @JsonProperty("1. open")
        private String open;

        @JsonProperty("2. high")
        private String high;

        @JsonProperty("3. low")
        private String low;

        @JsonProperty("4. close")
        private String close;

        @JsonProperty("5. volume")
        private String volume;

        // Getters and Setters
        public String getOpen() { return open; }
        public void setOpen(String open) { this.open = open; }

        public String getHigh() { return high; }
        public void setHigh(String high) { this.high = high; }

        public String getLow() { return low; }
        public void setLow(String low) { this.low = low; }

        public String getClose() { return close; }
        public void setClose(String close) { this.close = close; }

        public String getVolume() { return volume; }
        public void setVolume(String volume) { this.volume = volume; }
    }
}