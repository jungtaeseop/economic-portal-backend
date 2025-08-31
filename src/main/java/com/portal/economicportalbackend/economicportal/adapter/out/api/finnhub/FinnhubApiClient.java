package com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub;

import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubQuoteResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCandleResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCompanyResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubEconomicDataResponse;
import com.portal.economicportalbackend.economicportal.common.config.ApiClientConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Finnhub API 클라이언트
 * 주식 데이터 및 경제 지표 API와 통신하는 어댑터
 */
@Component
public class FinnhubApiClient {

    private static final Logger logger = LoggerFactory.getLogger(FinnhubApiClient.class);

    private final RestTemplate restTemplate;
    private final ApiClientConfig.FinnhubApiProperties finnhubProperties;

    @Autowired
    public FinnhubApiClient(RestTemplate restTemplate, 
                           ApiClientConfig.FinnhubApiProperties finnhubProperties) {
        this.restTemplate = restTemplate;
        this.finnhubProperties = finnhubProperties;
    }

    /**
     * 실시간 주식 시세 조회
     */
    public FinnhubQuoteResponse getQuote(String symbol) {
        logger.debug("Requesting quote for symbol: {}", symbol);
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/quote")
                .queryParam("symbol", symbol)
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubQuoteResponse.class);
    }

    /**
     * 캔들스틱 차트 데이터 조회 (일별)
     */
    public FinnhubCandleResponse getDailyCandles(String symbol, LocalDate from, LocalDate to) {
        logger.debug("Requesting daily candles for symbol: {} from {} to {}", symbol, from, to);
        
        long fromTimestamp = from.atStartOfDay().toEpochSecond(ZoneOffset.UTC);
        long toTimestamp = to.atStartOfDay().toEpochSecond(ZoneOffset.UTC);

        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/stock/candle")
                .queryParam("symbol", symbol)
                .queryParam("resolution", "D")
                .queryParam("from", fromTimestamp)
                .queryParam("to", toTimestamp)
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubCandleResponse.class);
    }

    /**
     * 캔들스틱 차트 데이터 조회 (주별)
     */
    public FinnhubCandleResponse getWeeklyCandles(String symbol, LocalDate from, LocalDate to) {
        logger.debug("Requesting weekly candles for symbol: {} from {} to {}", symbol, from, to);
        
        long fromTimestamp = from.atStartOfDay().toEpochSecond(ZoneOffset.UTC);
        long toTimestamp = to.atStartOfDay().toEpochSecond(ZoneOffset.UTC);

        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/stock/candle")
                .queryParam("symbol", symbol)
                .queryParam("resolution", "W")
                .queryParam("from", fromTimestamp)
                .queryParam("to", toTimestamp)
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubCandleResponse.class);
    }

    /**
     * 캔들스틱 차트 데이터 조회 (월별)
     */
    public FinnhubCandleResponse getMonthlyCandles(String symbol, LocalDate from, LocalDate to) {
        logger.debug("Requesting monthly candles for symbol: {} from {} to {}", symbol, from, to);
        
        long fromTimestamp = from.atStartOfDay().toEpochSecond(ZoneOffset.UTC);
        long toTimestamp = to.atStartOfDay().toEpochSecond(ZoneOffset.UTC);

        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/stock/candle")
                .queryParam("symbol", symbol)
                .queryParam("resolution", "M")
                .queryParam("from", fromTimestamp)
                .queryParam("to", toTimestamp)
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubCandleResponse.class);
    }

    /**
     * 최근 30일 일별 데이터 조회
     */
    public FinnhubCandleResponse getRecentDailyCandles(String symbol) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        return getDailyCandles(symbol, from, to);
    }

    /**
     * 회사 프로필 정보 조회
     */
    public FinnhubCompanyResponse getCompanyProfile(String symbol) {
        logger.debug("Requesting company profile for symbol: {}", symbol);
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/stock/profile2")
                .queryParam("symbol", symbol)
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubCompanyResponse.class);
    }

    /**
     * 경제 지표 데이터 조회 - GDP
     */
    public FinnhubEconomicDataResponse getUSGDP() {
        logger.debug("Requesting US GDP data");
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", "US-GDP")
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }

    /**
     * 경제 지표 데이터 조회 - 실업률
     */
    public FinnhubEconomicDataResponse getUSUnemploymentRate() {
        logger.debug("Requesting US unemployment rate data");
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", "US-UNRATE")
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }

    /**
     * 경제 지표 데이터 조회 - 인플레이션 (CPI)
     */
    public FinnhubEconomicDataResponse getUSInflationRate() {
        logger.debug("Requesting US inflation rate data");
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", "US-CPI")
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }

    /**
     * 경제 지표 데이터 조회 - 연방기금금리
     */
    public FinnhubEconomicDataResponse getUSFederalFundsRate() {
        logger.debug("Requesting US federal funds rate data");
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", "US-FEDFUNDS")
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }

    /**
     * 경제 지표 데이터 조회 - 산업생산지수
     */
    public FinnhubEconomicDataResponse getUSIndustrialProduction() {
        logger.debug("Requesting US industrial production data");
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", "US-INDPRO")
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }

    /**
     * 경제 지표 데이터 조회 - 소매판매
     */
    public FinnhubEconomicDataResponse getUSRetailSales() {
        logger.debug("Requesting US retail sales data");
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", "US-RSALES")
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }

    /**
     * 커스텀 경제 지표 코드로 데이터 조회
     */
    public FinnhubEconomicDataResponse getEconomicData(String code) {
        logger.debug("Requesting economic data for code: {}", code);
        
        String url = UriComponentsBuilder
                .fromHttpUrl(finnhubProperties.getBaseUrl())
                .path("/economic")
                .queryParam("code", code)
                .queryParam("token", finnhubProperties.getKey())
                .toUriString();

        return restTemplate.getForObject(url, FinnhubEconomicDataResponse.class);
    }
}