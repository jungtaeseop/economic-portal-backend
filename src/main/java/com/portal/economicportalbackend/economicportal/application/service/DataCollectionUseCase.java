package com.portal.economicportalbackend.economicportal.application.service;

import com.portal.economicportalbackend.economicportal.application.port.in.DataCollectionCommand;
import com.portal.economicportalbackend.economicportal.application.port.in.DataCollectionQuery;
import com.portal.economicportalbackend.economicportal.application.port.out.ExternalDataPort;
import com.portal.economicportalbackend.economicportal.application.port.out.DataPersistencePort;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicData;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 데이터 수집 유스케이스
 * 헥사고날 아키텍처의 도메인 서비스 계층
 */
@Service
public class DataCollectionUseCase implements DataCollectionCommand, DataCollectionQuery {

    private static final Logger logger = LoggerFactory.getLogger(DataCollectionUseCase.class);

    private final ExternalDataPort externalDataPort;
    private final DataPersistencePort dataPersistencePort;

    @Autowired
    public DataCollectionUseCase(ExternalDataPort externalDataPort, 
                                DataPersistencePort dataPersistencePort) {
        this.externalDataPort = externalDataPort;
        this.dataPersistencePort = dataPersistencePort;
    }

    @Override
    public CompletableFuture<DataCollectionResult> collectFredSeries(String seriesId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting FRED data collection for series: {}", seriesId);

                // 1. 외부 API에서 시리즈 정보 조회
                var seriesResponse = externalDataPort.getFredSeries(seriesId);
                if (seriesResponse == null) {
                    throw new DataCollectionException("No series data found for: " + seriesId);
                }

                // 2. 도메인 객체로 변환 및 저장
                EconomicIndicator indicator = dataPersistencePort.saveFredSeries(seriesResponse);
                
                // 3. 관측값 조회 및 저장
                var observationsResponse = externalDataPort.getFredObservations(seriesId);
                if (observationsResponse == null) {
                    throw new DataCollectionException("No observations data found for: " + seriesId);
                }

                List<EconomicData> dataList = dataPersistencePort.saveFredObservations(seriesId, observationsResponse);

                logger.info("Successfully collected FRED data for series: {}, {} observations saved", 
                          seriesId, dataList.size());

                return new DataCollectionResult(true, seriesId, dataList.size(), 
                                              "FRED data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting FRED data for series: {}", seriesId, e);
                return new DataCollectionResult(false, seriesId, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    @Override
    public CompletableFuture<DataCollectionResult> collectFredSeries(String seriesId, 
                                                                   LocalDate startDate, 
                                                                   LocalDate endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting FRED data collection for series: {} from {} to {}", 
                          seriesId, startDate, endDate);

                // 1. 시리즈 정보 조회 및 저장
                var seriesResponse = externalDataPort.getFredSeries(seriesId);
                if (seriesResponse == null) {
                    throw new DataCollectionException("No series data found for: " + seriesId);
                }

                dataPersistencePort.saveFredSeries(seriesResponse);
                
                // 2. 날짜 범위별 관측값 조회 및 저장
                var observationsResponse = externalDataPort.getFredObservations(seriesId, startDate, endDate);
                if (observationsResponse == null) {
                    throw new DataCollectionException("No observations data found for: " + seriesId);
                }

                List<EconomicData> dataList = dataPersistencePort.saveFredObservations(seriesId, observationsResponse);

                logger.info("Successfully collected FRED data for series: {}, {} observations saved", 
                          seriesId, dataList.size());

                return new DataCollectionResult(true, seriesId, dataList.size(), 
                                              "FRED data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting FRED data for series: {}", seriesId, e);
                return new DataCollectionResult(false, seriesId, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    @Override
    public CompletableFuture<DataCollectionResult> collectFinnhubStock(String symbol) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting Finnhub stock collection for symbol: {}", symbol);

                // 1. 회사 프로필 정보 수집
                var profileResponse = externalDataPort.getFinnhubCompanyProfile(symbol);
                if (profileResponse != null && profileResponse.getName() != null) {
                    dataPersistencePort.saveFinnhubCompanyProfile(symbol, profileResponse);
                }

                // 2. 최근 주가 데이터 수집
                var candleResponse = externalDataPort.getFinnhubRecentCandles(symbol);
                if (candleResponse == null || !candleResponse.isValid()) {
                    throw new DataCollectionException("No candle data found for: " + symbol);
                }

                List<EconomicData> dataList = dataPersistencePort.saveFinnhubCandles(symbol, candleResponse);

                logger.info("Successfully collected Finnhub stock data for symbol: {}, {} data points saved", 
                          symbol, dataList.size());

                return new DataCollectionResult(true, symbol, dataList.size(), 
                                              "Finnhub stock data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting Finnhub stock data for symbol: {}", symbol, e);
                return new DataCollectionResult(false, symbol, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    @Override
    public CompletableFuture<DataCollectionResult> collectFinnhubEconomicData(String indicatorCode) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting Finnhub economic data collection for: {}", indicatorCode);

                var response = externalDataPort.getFinnhubEconomicData(indicatorCode);
                if (response == null || !response.isValid()) {
                    throw new DataCollectionException("No economic data found for: " + indicatorCode);
                }

                List<EconomicData> dataList = dataPersistencePort.saveFinnhubEconomicData(indicatorCode, response);

                logger.info("Successfully collected Finnhub economic data for: {}, {} data points saved", 
                          indicatorCode, dataList.size());

                return new DataCollectionResult(true, indicatorCode, dataList.size(), 
                                              "Finnhub economic data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting Finnhub economic data for: {}", indicatorCode, e);
                return new DataCollectionResult(false, indicatorCode, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    @Override
    public CompletableFuture<List<DataCollectionResult>> collectMultipleFredSeries(List<String> seriesIds) {
        List<CompletableFuture<DataCollectionResult>> futures = seriesIds.stream()
                .map(this::collectFredSeries)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    @Override
    public CompletableFuture<List<DataCollectionResult>> collectMajorFinnhubStocks() {
        List<String> stocks = List.of("AAPL", "TSLA", "GOOGL", "MSFT", "AMZN", "META", "NVDA");
        
        List<CompletableFuture<DataCollectionResult>> futures = stocks.stream()
                .map(this::collectFinnhubStock)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    @Override
    public CompletableFuture<List<DataCollectionResult>> collectMajorFinnhubEconomicIndicators() {
        List<String> indicators = List.of("US-GDP", "US-UNRATE", "US-CPI", "US-FEDFUNDS", "US-INDPRO", "US-RSALES");
        
        List<CompletableFuture<DataCollectionResult>> futures = indicators.stream()
                .map(this::collectFinnhubEconomicData)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    public CompletableFuture<DataCollectionResult> collectFinnhubQuote(String symbol) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting Finnhub quote collection for symbol: {}", symbol);

                var response = externalDataPort.getFinnhubQuote(symbol);
                if (response == null || response.getCurrentPrice() == null) {
                    throw new DataCollectionException("No quote data found for: " + symbol);
                }

                EconomicData data = dataPersistencePort.saveFinnhubQuote(symbol, response);

                logger.info("Successfully collected Finnhub quote data for symbol: {}", symbol);

                return new DataCollectionResult(true, symbol, 1, 
                                              "Finnhub quote data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting Finnhub quote data for symbol: {}", symbol, e);
                return new DataCollectionResult(false, symbol, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    public CompletableFuture<DataCollectionResult> collectFinnhubCandles(String symbol, LocalDate startDate, LocalDate endDate) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting Finnhub candles collection for symbol: {} from {} to {}", 
                          symbol, startDate, endDate);

                var response = externalDataPort.getFinnhubCandles(symbol, startDate, endDate);
                if (response == null || !response.isValid()) {
                    throw new DataCollectionException("No candle data found for: " + symbol);
                }

                List<EconomicData> dataList = dataPersistencePort.saveFinnhubCandles(symbol, response);

                logger.info("Successfully collected Finnhub candle data for symbol: {}, {} data points saved", 
                          symbol, dataList.size());

                return new DataCollectionResult(true, symbol, dataList.size(), 
                                              "Finnhub candle data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting Finnhub candle data for symbol: {}", symbol, e);
                return new DataCollectionResult(false, symbol, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    public CompletableFuture<DataCollectionResult> collectFinnhubRecentCandles(String symbol) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting Finnhub recent candles collection for symbol: {}", symbol);

                var response = externalDataPort.getFinnhubRecentCandles(symbol);
                if (response == null || !response.isValid()) {
                    throw new DataCollectionException("No candle data found for: " + symbol);
                }

                List<EconomicData> dataList = dataPersistencePort.saveFinnhubCandles(symbol, response);

                logger.info("Successfully collected Finnhub candle data for symbol: {}, {} data points saved", 
                          symbol, dataList.size());

                return new DataCollectionResult(true, symbol, dataList.size(), 
                                              "Finnhub candle data collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting Finnhub candle data for symbol: {}", symbol, e);
                return new DataCollectionResult(false, symbol, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    public CompletableFuture<DataCollectionResult> collectFinnhubCompanyProfile(String symbol) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting Finnhub company profile collection for symbol: {}", symbol);

                var response = externalDataPort.getFinnhubCompanyProfile(symbol);
                if (response == null || response.getName() == null) {
                    throw new DataCollectionException("No company profile data found for: " + symbol);
                }

                EconomicIndicator indicator = dataPersistencePort.saveFinnhubCompanyProfile(symbol, response);

                logger.info("Successfully collected Finnhub company profile for symbol: {}", symbol);

                return new DataCollectionResult(true, symbol, 1, 
                                              "Finnhub company profile collection completed successfully");

            } catch (Exception e) {
                logger.error("Error collecting Finnhub company profile for symbol: {}", symbol, e);
                return new DataCollectionResult(false, symbol, 0, 
                                              "Error: " + e.getMessage());
            }
        });
    }

    public CompletableFuture<DataCollectionResult> collectCompleteStockData(String symbol) {
        return collectFinnhubCompanyProfile(symbol)
                .thenCompose(profileResult -> {
                    if (!profileResult.isSuccess()) {
                        return CompletableFuture.completedFuture(profileResult);
                    }
                    return collectFinnhubRecentCandles(symbol);
                });
    }

    @Override
    public CompletableFuture<List<DataCollectionResult>> getCollectionHistory() {
        // 수집 이력 조회 로직 (향후 구현)
        return CompletableFuture.completedFuture(List.of());
    }

    @Override
    public CompletableFuture<DataCollectionStatus> getCollectionStatus() {
        // 수집 상태 조회 로직 (향후 구현)
        return CompletableFuture.completedFuture(new DataCollectionStatus(true, "Service is running"));
    }

    /**
     * 데이터 수집 결과를 나타내는 클래스
     */
    public static class DataCollectionResult {
        private final boolean success;
        private final String identifier;
        private final int dataPointsCollected;
        private final String message;

        public DataCollectionResult(boolean success, String identifier, int dataPointsCollected, String message) {
            this.success = success;
            this.identifier = identifier;
            this.dataPointsCollected = dataPointsCollected;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getIdentifier() { return identifier; }
        public int getDataPointsCollected() { return dataPointsCollected; }
        public String getMessage() { return message; }

        @Override
        public String toString() {
            return String.format("DataCollectionResult{success=%s, identifier='%s', dataPoints=%d, message='%s'}", 
                               success, identifier, dataPointsCollected, message);
        }
    }

    /**
     * 데이터 수집 상태를 나타내는 클래스
     */
    public static class DataCollectionStatus {
        private final boolean running;
        private final String message;

        public DataCollectionStatus(boolean running, String message) {
            this.running = running;
            this.message = message;
        }

        public boolean isRunning() { return running; }
        public String getMessage() { return message; }
    }

    /**
     * 데이터 수집 예외
     */
    public static class DataCollectionException extends RuntimeException {
        public DataCollectionException(String message) {
            super(message);
        }
        
        public DataCollectionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}