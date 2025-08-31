package com.portal.economicportalbackend.economicportal.adapter.out.api.fred;

import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredObservationsResponse;
import com.portal.economicportalbackend.economicportal.common.config.ApiClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * FRED API 클라이언트
 * Federal Reserve Economic Data API와 통신하는 어댑터
 */
@Component
public class FredApiClient {

    private final RestTemplate restTemplate;
    private final ApiClientConfig.FredApiProperties fredProperties;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    public FredApiClient(RestTemplate restTemplate, ApiClientConfig.FredApiProperties fredProperties) {
        this.restTemplate = restTemplate;
        this.fredProperties = fredProperties;
    }

    /**
     * 시리즈 정보 조회
     */
    public FredSeriesResponse getSeries(String seriesId) {
        String url = UriComponentsBuilder
                .fromHttpUrl(fredProperties.getBaseUrl())
                .path("/series")
                .queryParam("series_id", seriesId)
                .queryParam("api_key", fredProperties.getKey())
                .queryParam("file_type", fredProperties.getFileType())
                .toUriString();

        return restTemplate.getForObject(url, FredSeriesResponse.class);
    }

    /**
     * 시리즈 관측값 조회
     */
    public FredObservationsResponse getObservations(String seriesId) {
        return getObservations(seriesId, null, null, null);
    }

    /**
     * 시리즈 관측값 조회 (날짜 범위 지정)
     */
    public FredObservationsResponse getObservations(String seriesId, LocalDate startDate, LocalDate endDate) {
        return getObservations(seriesId, startDate, endDate, null);
    }

    /**
     * 시리즈 관측값 조회 (제한 개수)
     */
    public FredObservationsResponse getObservations(String seriesId, Integer limit) {
        return getObservations(seriesId, null, null, limit);
    }

    /**
     * 시리즈 관측값 조회 (전체 옵션)
     */
    public FredObservationsResponse getObservations(String seriesId, LocalDate startDate, 
                                                   LocalDate endDate, Integer limit) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(fredProperties.getBaseUrl())
                .path("/series/observations")
                .queryParam("series_id", seriesId)
                .queryParam("api_key", fredProperties.getKey())
                .queryParam("file_type", fredProperties.getFileType())
                .queryParam("sort_order", "desc"); // 최신 데이터부터

        if (startDate != null) {
            builder.queryParam("observation_start", startDate.format(DATE_FORMATTER));
        }

        if (endDate != null) {
            builder.queryParam("observation_end", endDate.format(DATE_FORMATTER));
        }

        if (limit != null && limit > 0) {
            builder.queryParam("limit", limit);
        }

        String url = builder.toUriString();
        return restTemplate.getForObject(url, FredObservationsResponse.class);
    }

    /**
     * 최신 관측값 조회
     */
    public FredObservationsResponse getLatestObservations(String seriesId, int count) {
        return getObservations(seriesId, null, null, count);
    }
}