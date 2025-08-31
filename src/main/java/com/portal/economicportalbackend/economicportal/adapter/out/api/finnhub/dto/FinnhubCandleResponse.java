package com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Finnhub API 캔들스틱 차트 데이터 응답 DTO
 */
public class FinnhubCandleResponse {

    @JsonProperty("c")
    private List<BigDecimal> closePrices;

    @JsonProperty("h")
    private List<BigDecimal> highPrices;

    @JsonProperty("l")
    private List<BigDecimal> lowPrices;

    @JsonProperty("o")
    private List<BigDecimal> openPrices;

    @JsonProperty("t")
    private List<Long> timestamps;

    @JsonProperty("v")
    private List<Long> volumes;

    @JsonProperty("s")
    private String status;

    // 기본 생성자
    public FinnhubCandleResponse() {}

    // 데이터 유효성 검증
    public boolean isValid() {
        return "ok".equals(status) && 
               closePrices != null && !closePrices.isEmpty() &&
               timestamps != null && timestamps.size() == closePrices.size();
    }

    // 특정 인덱스의 캔들 데이터 추출
    public CandleData getCandleData(int index) {
        if (!isValid() || index < 0 || index >= closePrices.size()) {
            return null;
        }

        return new CandleData(
            timestamps.get(index),
            openPrices != null && index < openPrices.size() ? openPrices.get(index) : null,
            highPrices != null && index < highPrices.size() ? highPrices.get(index) : null,
            lowPrices != null && index < lowPrices.size() ? lowPrices.get(index) : null,
            closePrices.get(index),
            volumes != null && index < volumes.size() ? volumes.get(index) : null
        );
    }

    // 데이터 개수 반환
    public int getDataCount() {
        return closePrices != null ? closePrices.size() : 0;
    }

    // Getters and Setters
    public List<BigDecimal> getClosePrices() { return closePrices; }
    public void setClosePrices(List<BigDecimal> closePrices) { this.closePrices = closePrices; }

    public List<BigDecimal> getHighPrices() { return highPrices; }
    public void setHighPrices(List<BigDecimal> highPrices) { this.highPrices = highPrices; }

    public List<BigDecimal> getLowPrices() { return lowPrices; }
    public void setLowPrices(List<BigDecimal> lowPrices) { this.lowPrices = lowPrices; }

    public List<BigDecimal> getOpenPrices() { return openPrices; }
    public void setOpenPrices(List<BigDecimal> openPrices) { this.openPrices = openPrices; }

    public List<Long> getTimestamps() { return timestamps; }
    public void setTimestamps(List<Long> timestamps) { this.timestamps = timestamps; }

    public List<Long> getVolumes() { return volumes; }
    public void setVolumes(List<Long> volumes) { this.volumes = volumes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /**
     * 개별 캔들 데이터를 표현하는 내부 클래스
     */
    public static class CandleData {
        private final Long timestamp;
        private final BigDecimal open;
        private final BigDecimal high;
        private final BigDecimal low;
        private final BigDecimal close;
        private final Long volume;

        public CandleData(Long timestamp, BigDecimal open, BigDecimal high, 
                         BigDecimal low, BigDecimal close, Long volume) {
            this.timestamp = timestamp;
            this.open = open;
            this.high = high;
            this.low = low;
            this.close = close;
            this.volume = volume;
        }

        // Getters
        public Long getTimestamp() { return timestamp; }
        public BigDecimal getOpen() { return open; }
        public BigDecimal getHigh() { return high; }
        public BigDecimal getLow() { return low; }
        public BigDecimal getClose() { return close; }
        public Long getVolume() { return volume; }

        @Override
        public String toString() {
            return "CandleData{" +
                    "timestamp=" + timestamp +
                    ", open=" + open +
                    ", high=" + high +
                    ", low=" + low +
                    ", close=" + close +
                    ", volume=" + volume +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "FinnhubCandleResponse{" +
                "status='" + status + '\'' +
                ", dataCount=" + getDataCount() +
                '}';
    }
}