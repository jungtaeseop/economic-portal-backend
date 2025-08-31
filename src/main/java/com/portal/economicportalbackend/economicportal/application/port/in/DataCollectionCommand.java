package com.portal.economicportalbackend.economicportal.application.port.in;

import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase.DataCollectionResult;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 데이터 수집 명령 포트 (입력 포트)
 * 데이터 수집과 관련된 명령들을 정의
 */
public interface DataCollectionCommand {
    
    /**
     * FRED 시리즈 데이터 수집
     */
    CompletableFuture<DataCollectionResult> collectFredSeries(String seriesId);
    
    /**
     * FRED 시리즈 데이터 수집 (날짜 범위 지정)
     */
    CompletableFuture<DataCollectionResult> collectFredSeries(String seriesId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Finnhub 주식 데이터 수집
     */
    CompletableFuture<DataCollectionResult> collectFinnhubStock(String symbol);
    
    /**
     * Finnhub 경제 지표 데이터 수집
     */
    CompletableFuture<DataCollectionResult> collectFinnhubEconomicData(String indicatorCode);
    
    /**
     * 여러 FRED 시리즈 동시 수집
     */
    CompletableFuture<List<DataCollectionResult>> collectMultipleFredSeries(List<String> seriesIds);
    
    /**
     * 주요 Finnhub 주식 데이터 수집
     */
    CompletableFuture<List<DataCollectionResult>> collectMajorFinnhubStocks();
    
    /**
     * 주요 Finnhub 경제 지표 수집
     */
    CompletableFuture<List<DataCollectionResult>> collectMajorFinnhubEconomicIndicators();
}