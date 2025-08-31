package com.portal.economicportalbackend.economicportal.domain.repository;

import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicator;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicatorType;
import com.portal.economicportalbackend.economicportal.domain.model.DataSource;

import java.util.List;
import java.util.Optional;

/**
 * 경제 지표 도메인 레포지토리 인터페이스
 */
public interface EconomicIndicatorRepository {
    
    /**
     * 경제 지표 저장
     */
    EconomicIndicator save(EconomicIndicator indicator);
    
    /**
     * 시리즈 ID로 경제 지표 조회
     */
    Optional<EconomicIndicator> findBySeriesId(String seriesId);
    
    /**
     * 모든 활성 경제 지표 조회
     */
    List<EconomicIndicator> findAllActive();
    
    /**
     * 유형별 경제 지표 조회
     */
    List<EconomicIndicator> findByType(EconomicIndicatorType type);
    
    /**
     * 데이터 소스별 경제 지표 조회
     */
    List<EconomicIndicator> findBySource(DataSource source);
    
    /**
     * 제목으로 경제 지표 검색
     */
    List<EconomicIndicator> searchByTitle(String keyword);
    
    /**
     * 경제 지표 삭제
     */
    void deleteBySeriesId(String seriesId);
    
    /**
     * 시리즈 ID 존재 여부 확인
     */
    boolean existsBySeriesId(String seriesId);
}