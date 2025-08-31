package com.portal.economicportalbackend.economicportal.adapter.out.api;

import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.FredApiClient;
import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredObservationsResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.AlphaVantageApiClient;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageTimeSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageEconomicIndicatorResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.FinnhubApiClient;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubQuoteResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCandleResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCompanyResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubEconomicDataResponse;
import com.portal.economicportalbackend.economicportal.application.port.out.ExternalDataPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 외부 데이터 어댑터
 * ExternalDataPort의 구현체로 실제 API 클라이언트들을 사용하여 외부 데이터를 가져옴
 */
@Component
public class ExternalDataAdapter implements ExternalDataPort {

    private static final Logger logger = LoggerFactory.getLogger(ExternalDataAdapter.class);

    private final FredApiClient fredApiClient;
    private final AlphaVantageApiClient alphaVantageApiClient;
    private final FinnhubApiClient finnhubApiClient;

    @Autowired
    public ExternalDataAdapter(FredApiClient fredApiClient,
                              AlphaVantageApiClient alphaVantageApiClient,
                              FinnhubApiClient finnhubApiClient) {
        this.fredApiClient = fredApiClient;
        this.alphaVantageApiClient = alphaVantageApiClient;
        this.finnhubApiClient = finnhubApiClient;
    }

    // FRED API 관련 메서드
    @Override
    public FredSeriesResponse getFredSeries(String seriesId) {
        try {
            logger.debug("Fetching FRED series: {}", seriesId);
            return fredApiClient.getSeries(seriesId);
        } catch (Exception e) {
            logger.error("Error fetching FRED series: {}", seriesId, e);
            throw new ExternalDataException("Failed to fetch FRED series: " + seriesId, e);
        }
    }

    @Override
    public FredObservationsResponse getFredObservations(String seriesId) {
        try {
            logger.debug("Fetching FRED observations: {}", seriesId);
            return fredApiClient.getObservations(seriesId);
        } catch (Exception e) {
            logger.error("Error fetching FRED observations: {}", seriesId, e);
            throw new ExternalDataException("Failed to fetch FRED observations: " + seriesId, e);
        }
    }

    @Override
    public FredObservationsResponse getFredObservations(String seriesId, LocalDate startDate, LocalDate endDate) {
        try {
            logger.debug("Fetching FRED observations: {} from {} to {}", seriesId, startDate, endDate);
            return fredApiClient.getObservations(seriesId, startDate, endDate);
        } catch (Exception e) {
            logger.error("Error fetching FRED observations: {} from {} to {}", seriesId, startDate, endDate, e);
            throw new ExternalDataException("Failed to fetch FRED observations: " + seriesId, e);
        }
    }

    // Alpha Vantage API 관련 메서드
    @Override
    public AlphaVantageTimeSeriesResponse getAlphaVantageTimeSeries(String symbol) {
        try {
            logger.debug("Fetching Alpha Vantage time series: {}", symbol);
            return alphaVantageApiClient.getDailyTimeSeries(symbol);
        } catch (Exception e) {
            logger.error("Error fetching Alpha Vantage time series: {}", symbol, e);
            throw new ExternalDataException("Failed to fetch Alpha Vantage time series: " + symbol, e);
        }
    }

    @Override
    public AlphaVantageEconomicIndicatorResponse getAlphaVantageEconomicIndicator(String indicatorType) {
        try {
            logger.debug("Fetching Alpha Vantage economic indicator: {}", indicatorType);
            
            switch (indicatorType.toUpperCase()) {
                case "GDP":
                case "REAL_GDP":
                    return alphaVantageApiClient.getRealGDP();
                case "INFLATION":
                    return alphaVantageApiClient.getInflation();
                case "UNEMPLOYMENT":
                    return alphaVantageApiClient.getUnemploymentRate();
                case "FEDERAL_FUNDS_RATE":
                    return alphaVantageApiClient.getFederalFundsRate();
                case "CPI":
                    return alphaVantageApiClient.getCPI();
                default:
                    throw new ExternalDataException("Unsupported indicator type: " + indicatorType);
            }
        } catch (Exception e) {
            logger.error("Error fetching Alpha Vantage economic indicator: {}", indicatorType, e);
            throw new ExternalDataException("Failed to fetch Alpha Vantage economic indicator: " + indicatorType, e);
        }
    }

    // Finnhub API 관련 메서드
    @Override
    public FinnhubQuoteResponse getFinnhubQuote(String symbol) {
        try {
            logger.debug("Fetching Finnhub quote: {}", symbol);
            return finnhubApiClient.getQuote(symbol);
        } catch (Exception e) {
            logger.error("Error fetching Finnhub quote: {}", symbol, e);
            throw new ExternalDataException("Failed to fetch Finnhub quote: " + symbol, e);
        }
    }

    @Override
    public FinnhubCandleResponse getFinnhubRecentCandles(String symbol) {
        try {
            logger.debug("Fetching Finnhub recent candles: {}", symbol);
            return finnhubApiClient.getRecentDailyCandles(symbol);
        } catch (Exception e) {
            logger.error("Error fetching Finnhub recent candles: {}", symbol, e);
            throw new ExternalDataException("Failed to fetch Finnhub recent candles: " + symbol, e);
        }
    }

    @Override
    public FinnhubCandleResponse getFinnhubCandles(String symbol, LocalDate startDate, LocalDate endDate) {
        try {
            logger.debug("Fetching Finnhub candles: {} from {} to {}", symbol, startDate, endDate);
            return finnhubApiClient.getDailyCandles(symbol, startDate, endDate);
        } catch (Exception e) {
            logger.error("Error fetching Finnhub candles: {} from {} to {}", symbol, startDate, endDate, e);
            throw new ExternalDataException("Failed to fetch Finnhub candles: " + symbol, e);
        }
    }

    @Override
    public FinnhubCompanyResponse getFinnhubCompanyProfile(String symbol) {
        try {
            logger.debug("Fetching Finnhub company profile: {}", symbol);
            return finnhubApiClient.getCompanyProfile(symbol);
        } catch (Exception e) {
            logger.error("Error fetching Finnhub company profile: {}", symbol, e);
            throw new ExternalDataException("Failed to fetch Finnhub company profile: " + symbol, e);
        }
    }

    @Override
    public FinnhubEconomicDataResponse getFinnhubEconomicData(String indicatorCode) {
        try {
            logger.debug("Fetching Finnhub economic data: {}", indicatorCode);
            return finnhubApiClient.getEconomicData(indicatorCode);
        } catch (Exception e) {
            logger.error("Error fetching Finnhub economic data: {}", indicatorCode, e);
            throw new ExternalDataException("Failed to fetch Finnhub economic data: " + indicatorCode, e);
        }
    }

    /**
     * 외부 데이터 접근 예외
     */
    public static class ExternalDataException extends RuntimeException {
        public ExternalDataException(String message) {
            super(message);
        }
        
        public ExternalDataException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}