package com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Finnhub API 경제 데이터 응답 DTO
 */
public class FinnhubEconomicDataResponse {

    @JsonProperty("data")
    private List<EconomicDataPoint> data;

    @JsonProperty("code")
    private String code;

    // 기본 생성자
    public FinnhubEconomicDataResponse() {}

    // 데이터 유효성 검증
    public boolean isValid() {
        return data != null && !data.isEmpty();
    }

    // 최신 데이터 포인트 반환
    public EconomicDataPoint getLatestDataPoint() {
        if (!isValid()) {
            return null;
        }
        return data.get(data.size() - 1);
    }

    // Getters and Setters
    public List<EconomicDataPoint> getData() { return data; }
    public void setData(List<EconomicDataPoint> data) { this.data = data; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    /**
     * 개별 경제 데이터 포인트를 표현하는 내부 클래스
     */
    public static class EconomicDataPoint {
        
        @JsonProperty("period")
        private String period;

        @JsonProperty("v")
        private BigDecimal value;

        // 기본 생성자
        public EconomicDataPoint() {}

        public EconomicDataPoint(String period, BigDecimal value) {
            this.period = period;
            this.value = value;
        }

        // Getters and Setters
        public String getPeriod() { return period; }
        public void setPeriod(String period) { this.period = period; }

        public BigDecimal getValue() { return value; }
        public void setValue(BigDecimal value) { this.value = value; }

        @Override
        public String toString() {
            return "EconomicDataPoint{" +
                    "period='" + period + '\'' +
                    ", value=" + value +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "FinnhubEconomicDataResponse{" +
                "code='" + code + '\'' +
                ", dataCount=" + (data != null ? data.size() : 0) +
                '}';
    }
}