package com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage;

import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageTimeSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageEconomicIndicatorResponse;
import com.portal.economicportalbackend.economicportal.common.config.ApiClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Alpha Vantage API 클라이언트
 * 주식 데이터 및 경제 지표 API와 통신하는 어댑터
 */
@Component
public class AlphaVantageApiClient {

    private final RestTemplate restTemplate;
    private final ApiClientConfig.AlphaVantageApiProperties alphaVantageProperties;

    @Autowired
    public AlphaVantageApiClient(RestTemplate restTemplate, 
                                ApiClientConfig.AlphaVantageApiProperties alphaVantageProperties) {
        this.restTemplate = restTemplate;
        this.alphaVantageProperties = alphaVantageProperties;
    }

    /**
     * 일별 시계열 데이터 조회 (주식)
     */
    public AlphaVantageTimeSeriesResponse getDailyTimeSeries(String symbol) {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "TIME_SERIES_DAILY")
                .queryParam("symbol", symbol)
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageTimeSeriesResponse.class);
    }

    /**
     * 주별 시계열 데이터 조회 (주식)
     */
    public AlphaVantageTimeSeriesResponse getWeeklyTimeSeries(String symbol) {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "TIME_SERIES_WEEKLY")
                .queryParam("symbol", symbol)
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageTimeSeriesResponse.class);
    }

    /**
     * 월별 시계열 데이터 조회 (주식)
     */
    public AlphaVantageTimeSeriesResponse getMonthlyTimeSeries(String symbol) {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "TIME_SERIES_MONTHLY")
                .queryParam("symbol", symbol)
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageTimeSeriesResponse.class);
    }

    /**
     * GDP 데이터 조회
     */
    public AlphaVantageEconomicIndicatorResponse getRealGDP() {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "REAL_GDP")
                .queryParam("interval", "annual")
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageEconomicIndicatorResponse.class);
    }

    /**
     * 인플레이션 데이터 조회
     */
    public AlphaVantageEconomicIndicatorResponse getInflation() {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "INFLATION")
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageEconomicIndicatorResponse.class);
    }

    /**
     * 실업률 데이터 조회
     */
    public AlphaVantageEconomicIndicatorResponse getUnemploymentRate() {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "UNEMPLOYMENT")
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageEconomicIndicatorResponse.class);
    }

    /**
     * 연방기금금리 데이터 조회
     */
    public AlphaVantageEconomicIndicatorResponse getFederalFundsRate() {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "FEDERAL_FUNDS_RATE")
                .queryParam("interval", "monthly")
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageEconomicIndicatorResponse.class);
    }

    /**
     * 소비자물가지수 데이터 조회
     */
    public AlphaVantageEconomicIndicatorResponse getCPI() {
        String url = UriComponentsBuilder
                .fromHttpUrl(alphaVantageProperties.getBaseUrl())
                .queryParam("function", "CPI")
                .queryParam("interval", "monthly")
                .queryParam("apikey", alphaVantageProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, AlphaVantageEconomicIndicatorResponse.class);
    }
}