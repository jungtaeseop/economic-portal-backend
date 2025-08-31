package com.portal.economicportalbackend.economicportal.domain.repository;

import com.portal.economicportalbackend.economicportal.domain.model.EconomicData;
import com.portal.economicportalbackend.economicportal.domain.model.DataStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 경제 데이터 도메인 레포지토리 인터페이스
 */
public interface EconomicDataRepository {
    
    /**
     * 경제 데이터 저장
     */
    EconomicData save(EconomicData data);
    
    /**
     * 경제 데이터 일괄 저장
     */
    List<EconomicData> saveAll(List<EconomicData> dataList);
    
    /**
     * 시리즈 ID와 날짜로 경제 데이터 조회
     */
    Optional<EconomicData> findBySeriesIdAndDate(String seriesId, LocalDate date);
    
    /**
     * 시리즈 ID로 모든 경제 데이터 조회 (날짜 역순)
     */
    List<EconomicData> findBySeriesIdOrderByDateDesc(String seriesId);
    
    /**
     * 시리즈 ID와 날짜 범위로 경제 데이터 조회
     */
    List<EconomicData> findBySeriesIdAndDateBetween(String seriesId, LocalDate startDate, LocalDate endDate);
    
    /**
     * 시리즈 ID의 최신 데이터 조회
     */
    Optional<EconomicData> findLatestBySeriesId(String seriesId);
    
    /**
     * 시리즈 ID의 지정된 개수만큼 최신 데이터 조회
     */
    List<EconomicData> findLatestBySeriesId(String seriesId, int limit);
    
    /**
     * 상태별 경제 데이터 조회
     */
    List<EconomicData> findByStatus(DataStatus status);
    
    /**
     * 특정 날짜 이후의 데이터 개수 조회
     */
    long countBySeriesIdAndDateAfter(String seriesId, LocalDate date);
    
    /**
     * 경제 데이터 삭제
     */
    void deleteBySeriesIdAndDate(String seriesId, LocalDate date);
    
    /**
     * 시리즈의 모든 데이터 삭제
     */
    void deleteAllBySeriesId(String seriesId);
}