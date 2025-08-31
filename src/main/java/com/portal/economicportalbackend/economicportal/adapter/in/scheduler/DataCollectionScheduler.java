package com.portal.economicportalbackend.economicportal.adapter.in.scheduler;

import com.portal.economicportalbackend.economicportal.application.port.in.DataCollectionCommand;
import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 데이터 수집 스케줄러 어댑터 (입력 어댑터)
 * 주기적으로 데이터 수집 유스케이스를 호출하여 경제 데이터를 수집
 */
@Component
public class DataCollectionScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DataCollectionScheduler.class);

    private final DataCollectionCommand dataCollectionCommand;
    private boolean initialDataCollected = false;

    @Autowired
    public DataCollectionScheduler(DataCollectionCommand dataCollectionCommand) {
        this.dataCollectionCommand = dataCollectionCommand;
    }

    /**
     * 애플리케이션 시작 시 초기 데이터 수집
     */
    @EventListener(ApplicationReadyEvent.class)
    @Async
    public void collectInitialData() {
        if (initialDataCollected) {
            return;
        }

        logger.info("Starting initial data collection...");

        try {
            // FRED 주요 지표들
            List<String> fredSeries = Arrays.asList(
                "GDP",      // GDP
                "UNRATE",   // Unemployment Rate
                "FEDFUNDS", // Federal Funds Rate
                "CPIAUCSL", // Consumer Price Index
                "INDPRO"    // Industrial Production Index
            );

            // FRED 데이터 수집
            dataCollectionCommand.collectMultipleFredSeries(fredSeries)
                .thenAccept(results -> {
                    logger.info("FRED data collection completed: {} series processed", results.size());
                    results.forEach(result -> 
                        logger.info("Series {}: {} ({})", 
                                  result.getIdentifier(), 
                                  result.isSuccess() ? "SUCCESS" : "FAILED",
                                  result.getDataPointsCollected())
                    );
                })
                .exceptionally(throwable -> {
                    logger.error("FRED data collection failed", throwable);
                    return null;
                });

            // Alpha Vantage 주요 주식들 (API 호출 제한으로 인해 주석 처리)
            /*
            List<String> stocks = Arrays.asList("AAPL", "GOOGL", "MSFT", "TSLA");
            
            for (String stock : stocks) {
                // Alpha Vantage 비활성화됨
                    .thenAccept(result -> 
                        logger.info("Stock {}: {} ({})", 
                                  result.getIdentifier(), 
                                  result.isSuccess() ? "SUCCESS" : "FAILED",
                                  result.getDataPointsCollected())
                    )
                    .exceptionally(throwable -> {
                        logger.error("Stock data collection failed for {}", stock, throwable);
                        return null;
                    });
                
                // API 호출 제한을 위한 지연
                Thread.sleep(1000);
            }

            // Alpha Vantage 경제 지표들
            // Alpha Vantage 지표들 비활성화됨
        CompletableFuture.completedFuture(List.of())
                .thenAccept(results -> {
                    logger.info("Economic indicators collection completed: {} indicators processed", results.size());
                    results.forEach(result -> 
                        logger.info("Indicator {}: {} ({})", 
                                  result.getIdentifier(), 
                                  result.isSuccess() ? "SUCCESS" : "FAILED",
                                  result.getDataPointsCollected())
                    );
                })
                .exceptionally(throwable -> {
                    logger.error("Economic indicators collection failed", throwable);
                    return null;
                });
            */

            // Alpha Vantage API 호출 제한으로 인해 자동 수집 비활성화
            logger.info("Alpha Vantage automatic collection disabled due to API rate limits");
            logger.info("You can manually collect Alpha Vantage data using the REST API endpoints:");
            logger.info("GET /api/data-collection/stock/AAPL");
            logger.info("GET /api/data-collection/economic/REAL_GDP");

            // Finnhub 주요 주식 데이터 수집
            dataCollectionCommand.collectMajorFinnhubStocks()
                .thenAccept(results -> {
                    logger.info("Finnhub stocks collection completed: {} stocks processed", results.size());
                    results.forEach(result -> 
                        logger.info("Finnhub Stock {}: {} ({})", 
                                  result.getIdentifier(), 
                                  result.isSuccess() ? "SUCCESS" : "FAILED",
                                  result.getDataPointsCollected())
                    );
                })
                .exceptionally(throwable -> {
                    logger.error("Finnhub stocks data collection failed", throwable);
                    return null;
                });

            // Finnhub 주요 경제 지표 수집
            dataCollectionCommand.collectMajorFinnhubEconomicIndicators()
                .thenAccept(results -> {
                    logger.info("Finnhub economic indicators collection completed: {} indicators processed", results.size());
                    results.forEach(result -> 
                        logger.info("Finnhub Indicator {}: {} ({})", 
                                  result.getIdentifier(), 
                                  result.isSuccess() ? "SUCCESS" : "FAILED",
                                  result.getDataPointsCollected())
                    );
                })
                .exceptionally(throwable -> {
                    logger.error("Finnhub economic indicators collection failed", throwable);
                    return null;
                });

            initialDataCollected = true;
            logger.info("Initial data collection completed successfully");

        } catch (Exception e) {
            logger.error("Error during initial data collection", e);
        }
    }

    /**
     * 매일 오전 9시에 FRED 데이터 업데이트
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Async
    public void dailyFredDataUpdate() {
        logger.info("Starting daily FRED data update...");

        List<String> fredSeries = Arrays.asList(
            "GDP", "UNRATE", "FEDFUNDS", "CPIAUCSL", "INDPRO"
        );

        dataCollectionCommand.collectMultipleFredSeries(fredSeries)
            .thenAccept(results -> {
                logger.info("Daily FRED update completed: {} series updated", results.size());
                results.forEach(result -> 
                    logger.info("Series {}: {} new data points", 
                              result.getIdentifier(), 
                              result.getDataPointsCollected())
                );
            })
            .exceptionally(throwable -> {
                logger.error("Daily FRED update failed", throwable);
                return null;
            });
    }

    /**
     * 매주 월요일 오전 10시에 주식 데이터 업데이트
     */
    @Scheduled(cron = "0 0 10 * * MON")
    @Async
    public void weeklyStockDataUpdate() {
        logger.info("Starting weekly stock data update...");

        List<String> stocks = Arrays.asList("AAPL", "GOOGL", "MSFT", "TSLA");
        
        // Alpha Vantage 주식 데이터 수집은 현재 비활성화됨 (API 제한)
        logger.info("Alpha Vantage stock data collection is disabled due to API rate limits");
        
        logger.info("Weekly stock data update completed");
    }

    /**
     * 매월 1일 오전 11시에 경제 지표 업데이트
     */
    @Scheduled(cron = "0 0 11 1 * ?")
    @Async
    public void monthlyEconomicIndicatorsUpdate() {
        logger.info("Starting monthly economic indicators update...");

        // Alpha Vantage 지표들 비활성화됨 (API 제한)
        logger.info("Alpha Vantage economic indicators collection is disabled due to API rate limits");
    }

    /**
     * 매일 오전 8시에 Finnhub 주식 데이터 업데이트
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Async
    public void dailyFinnhubStockUpdate() {
        logger.info("Starting daily Finnhub stock data update...");

        List<String> stocks = Arrays.asList("AAPL", "TSLA", "GOOGL", "MSFT", "AMZN", "META", "NVDA");
        
        for (String stock : stocks) {
            try {
                ((DataCollectionUseCase)dataCollectionCommand).collectFinnhubRecentCandles(stock)
                    .thenAccept(result -> 
                        logger.info("Finnhub Stock {}: {} new data points", 
                                  result.getIdentifier(), 
                                  result.getDataPointsCollected())
                    )
                    .exceptionally(throwable -> {
                        logger.error("Finnhub stock update failed for {}", stock, throwable);
                        return null;
                    });
                
                // API 호출 제한을 위한 지연
                Thread.sleep(300);
            } catch (InterruptedException e) {
                logger.error("Finnhub stock update interrupted", e);
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        logger.info("Daily Finnhub stock data update completed");
    }

    /**
     * 매주 금요일 오후 3시에 Finnhub 경제 지표 업데이트
     */
    @Scheduled(cron = "0 0 15 * * FRI")
    @Async
    public void weeklyFinnhubEconomicUpdate() {
        logger.info("Starting weekly Finnhub economic indicators update...");

        dataCollectionCommand.collectMajorFinnhubEconomicIndicators()
            .thenAccept(results -> {
                logger.info("Weekly Finnhub economic indicators update completed: {} indicators updated", results.size());
                results.forEach(result -> 
                    logger.info("Finnhub Indicator {}: {} new data points", 
                              result.getIdentifier(), 
                              result.getDataPointsCollected())
                );
            })
            .exceptionally(throwable -> {
                logger.error("Weekly Finnhub economic indicators update failed", throwable);
                return null;
            });
    }

    /**
     * 수동으로 초기 데이터 수집 트리거 (테스트용)
     */
    public void triggerInitialDataCollection() {
        logger.info("Manual trigger for initial data collection");
        initialDataCollected = false;
        //collectInitialData();
    }
}