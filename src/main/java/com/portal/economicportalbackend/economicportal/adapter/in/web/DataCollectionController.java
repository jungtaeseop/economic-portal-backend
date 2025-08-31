package com.portal.economicportalbackend.economicportal.adapter.in.web;

import com.portal.economicportalbackend.economicportal.application.port.in.DataCollectionCommand;
import com.portal.economicportalbackend.economicportal.application.port.in.DataCollectionQuery;
import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase;
import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase.DataCollectionResult;
import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase.DataCollectionStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 데이터 수집 웹 어댑터 (입력 어댑터)
 * REST API를 통해 데이터 수집 유스케이스를 호출
 */
@RestController
@RequestMapping("/api/data-collection")
public class DataCollectionController {

    private static final Logger logger = LoggerFactory.getLogger(DataCollectionController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DataCollectionCommand dataCollectionCommand;
    private final DataCollectionQuery dataCollectionQuery;

    @Autowired
    public DataCollectionController(DataCollectionCommand dataCollectionCommand,
                                   DataCollectionQuery dataCollectionQuery) {
        this.dataCollectionCommand = dataCollectionCommand;
        this.dataCollectionQuery = dataCollectionQuery;
    }

    /**
     * FRED 시리즈 데이터 수집
     * GET /api/data-collection/fred/{seriesId}
     */
    @GetMapping("/fred/{seriesId}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectFredSeries(
            @PathVariable String seriesId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        logger.info("Collecting FRED series: {} from {} to {}", seriesId, startDate, endDate);

        CompletableFuture<DataCollectionResult> future;
        
        if (startDate != null && endDate != null) {
            LocalDate start = LocalDate.parse(startDate, DATE_FORMATTER);
            LocalDate end = LocalDate.parse(endDate, DATE_FORMATTER);
            future = dataCollectionCommand.collectFredSeries(seriesId, start, end);
        } else {
            future = dataCollectionCommand.collectFredSeries(seriesId);
        }

        return future.thenApply(result -> {
            if (result.isSuccess()) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
        });
    }

    /**
     * Alpha Vantage 주식 데이터 수집
     * GET /api/data-collection/stock/{symbol}
     */
    @GetMapping("/stock/{symbol}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectStock(
            @PathVariable String symbol) {
        
        logger.info("Collecting stock data for symbol: {}", symbol);

        // Alpha Vantage는 현재 지원하지 않음 (API 제한)
        DataCollectionResult result = new DataCollectionResult(false, symbol, 0, "Alpha Vantage API is currently disabled due to rate limits");
        return CompletableFuture.completedFuture(ResponseEntity.badRequest().body(result));
    }

    /**
     * Alpha Vantage 경제 지표 수집
     * GET /api/data-collection/economic/{indicator}
     */
    @GetMapping("/economic/{indicator}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectEconomicIndicator(
            @PathVariable String indicator) {
        
        logger.info("Collecting economic indicator: {}", indicator);

        // Alpha Vantage는 현재 지원하지 않음 (API 제한)
        DataCollectionResult result = new DataCollectionResult(false, indicator, 0, "Alpha Vantage API is currently disabled due to rate limits");
        return CompletableFuture.completedFuture(ResponseEntity.badRequest().body(result));
    }

    /**
     * 여러 FRED 시리즈 동시 수집
     * POST /api/data-collection/fred/batch
     */
    @PostMapping("/fred/batch")
    public CompletableFuture<ResponseEntity<List<DataCollectionResult>>> collectMultipleFredSeries(
            @RequestBody List<String> seriesIds) {
        
        logger.info("Collecting multiple FRED series: {}", seriesIds);

        return dataCollectionCommand.collectMultipleFredSeries(seriesIds)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * 모든 주요 경제 지표 수집
     * POST /api/data-collection/economic/all
     */
    @PostMapping("/economic/all")
    public CompletableFuture<ResponseEntity<List<DataCollectionResult>>> collectAllMajorIndicators() {
        
        logger.info("Collecting all major economic indicators");

        // Alpha Vantage는 현재 지원하지 않음 (API 제한)
        return CompletableFuture.completedFuture(ResponseEntity.ok(List.of()));
    }

    /**
     * Finnhub 실시간 주식 시세 수집
     * GET /api/data-collection/finnhub/quote/{symbol}
     */
    @GetMapping("/finnhub/quote/{symbol}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectFinnhubQuote(
            @PathVariable String symbol) {
        
        logger.info("Collecting Finnhub quote for symbol: {}", symbol);

        return dataCollectionCommand.collectFinnhubStock(symbol)
                .thenApply(result -> {
                    if (result.isSuccess()) {
                        return ResponseEntity.ok(result);
                    } else {
                        return ResponseEntity.badRequest().body(result);
                    }
                });
    }

    /**
     * Finnhub 캔들스틱 데이터 수집 (최근 30일)
     * GET /api/data-collection/finnhub/candles/{symbol}
     */
    @GetMapping("/finnhub/candles/{symbol}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectFinnhubCandles(
            @PathVariable String symbol,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        logger.info("Collecting Finnhub candles for symbol: {} from {} to {}", symbol, startDate, endDate);

        CompletableFuture<DataCollectionResult> future;
        
        if (startDate != null && endDate != null) {
            LocalDate start = LocalDate.parse(startDate, DATE_FORMATTER);
            LocalDate end = LocalDate.parse(endDate, DATE_FORMATTER);
            future = ((DataCollectionUseCase)dataCollectionCommand).collectFinnhubCandles(symbol, start, end);
        } else {
            future = ((DataCollectionUseCase)dataCollectionCommand).collectFinnhubRecentCandles(symbol);
        }

        return future.thenApply(result -> {
            if (result.isSuccess()) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
        });
    }

    /**
     * Finnhub 회사 프로필 정보 수집
     * GET /api/data-collection/finnhub/profile/{symbol}
     */
    @GetMapping("/finnhub/profile/{symbol}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectFinnhubCompanyProfile(
            @PathVariable String symbol) {
        
        logger.info("Collecting Finnhub company profile for symbol: {}", symbol);

        return ((DataCollectionUseCase)dataCollectionCommand).collectFinnhubCompanyProfile(symbol)
                .thenApply(result -> {
                    if (result.isSuccess()) {
                        return ResponseEntity.ok(result);
                    } else {
                        return ResponseEntity.badRequest().body(result);
                    }
                });
    }

    /**
     * Finnhub 경제 지표 데이터 수집
     * GET /api/data-collection/finnhub/economic/{code}
     */
    @GetMapping("/finnhub/economic/{code}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectFinnhubEconomicData(
            @PathVariable String code) {
        
        logger.info("Collecting Finnhub economic data for code: {}", code);

        return dataCollectionCommand.collectFinnhubEconomicData(code)
                .thenApply(result -> {
                    if (result.isSuccess()) {
                        return ResponseEntity.ok(result);
                    } else {
                        return ResponseEntity.badRequest().body(result);
                    }
                });
    }

    /**
     * Finnhub 주요 경제 지표 수집
     * POST /api/data-collection/finnhub/economic/all
     */
    @PostMapping("/finnhub/economic/all")
    public CompletableFuture<ResponseEntity<List<DataCollectionResult>>> collectFinnhubMajorEconomicIndicators() {
        
        logger.info("Collecting all major Finnhub economic indicators");

        return dataCollectionCommand.collectMajorFinnhubEconomicIndicators()
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Finnhub 주요 주식 데이터 수집 (Apple, Tesla 등)
     * POST /api/data-collection/finnhub/stocks/major
     */
    @PostMapping("/finnhub/stocks/major")
    public CompletableFuture<ResponseEntity<List<DataCollectionResult>>> collectFinnhubMajorStocks() {
        
        logger.info("Collecting major stocks from Finnhub");

        return dataCollectionCommand.collectMajorFinnhubStocks()
                .thenApply(ResponseEntity::ok);
    }

    /**
     * 개별 주식의 완전한 데이터 수집 (프로필 + 최근 주가)
     * GET /api/data-collection/finnhub/complete/{symbol}
     */
    @GetMapping("/finnhub/complete/{symbol}")
    public CompletableFuture<ResponseEntity<DataCollectionResult>> collectCompleteStockData(
            @PathVariable String symbol) {
        
        logger.info("Collecting complete stock data for symbol: {}", symbol);

        return ((DataCollectionUseCase)dataCollectionCommand).collectCompleteStockData(symbol)
                .thenApply(result -> {
                    if (result.isSuccess()) {
                        return ResponseEntity.ok(result);
                    } else {
                        return ResponseEntity.badRequest().body(result);
                    }
                });
    }

    /**
     * 샘플 데이터 수집 (테스트용)
     * POST /api/data-collection/sample
     */
    @PostMapping("/sample")
    public CompletableFuture<ResponseEntity<String>> collectSampleData() {
        
        logger.info("Collecting sample data for testing");

        // FRED 샘플 데이터
        CompletableFuture<DataCollectionResult> fredGdp = dataCollectionCommand.collectFredSeries("GDP");
        CompletableFuture<DataCollectionResult> fredUnemployment = dataCollectionCommand.collectFredSeries("UNRATE");
        
        // Alpha Vantage 샘플 데이터 (주석 처리 - 요금 제한)
        // CompletableFuture<DataCollectionResult> stockAAPL = dataCollectionCommand.collectAlphaVantageStock("AAPL");
        // CompletableFuture<DataCollectionResult> economicGDP = dataCollectionCommand.collectAlphaVantageEconomicIndicator("REAL_GDP");
        
        // Finnhub 샘플 데이터
        CompletableFuture<DataCollectionResult> finnhubApple = ((DataCollectionUseCase)dataCollectionCommand).collectCompleteStockData("AAPL");
        CompletableFuture<DataCollectionResult> finnhubTesla = ((DataCollectionUseCase)dataCollectionCommand).collectCompleteStockData("TSLA");
        CompletableFuture<DataCollectionResult> finnhubGdp = dataCollectionCommand.collectFinnhubEconomicData("US-GDP");

        return CompletableFuture.allOf(fredGdp, fredUnemployment, finnhubApple, finnhubTesla, finnhubGdp)
                .thenApply(v -> {
                    StringBuilder result = new StringBuilder("Sample data collection completed:\n");
                    result.append("FRED GDP: ").append(fredGdp.join().getMessage()).append("\n");
                    result.append("FRED Unemployment: ").append(fredUnemployment.join().getMessage()).append("\n");
                    result.append("Finnhub Apple: ").append(finnhubApple.join().getMessage()).append("\n");
                    result.append("Finnhub Tesla: ").append(finnhubTesla.join().getMessage()).append("\n");
                    result.append("Finnhub GDP: ").append(finnhubGdp.join().getMessage()).append("\n");
                    
                    return ResponseEntity.ok(result.toString());
                });
    }

    /**
     * 수집 상태 확인
     * GET /api/data-collection/status
     */
    @GetMapping("/status")
    public CompletableFuture<ResponseEntity<DataCollectionStatus>> getStatus() {
        return dataCollectionQuery.getCollectionStatus()
                .thenApply(ResponseEntity::ok);
    }
}