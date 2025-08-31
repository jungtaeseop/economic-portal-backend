package com.portal.economicportalbackend.economicportal.adapter.out.persistence.repository;

import com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity.EconomicIndicatorEntity;
import com.portal.economicportalbackend.economicportal.domain.model.DataSource;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicatorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 경제 지표 JPA Repository
 */
@Repository
public interface JpaEconomicIndicatorRepository extends JpaRepository<EconomicIndicatorEntity, Long> {

    /**
     * 시리즈 ID로 경제 지표 조회
     */
    Optional<EconomicIndicatorEntity> findBySeriesId(String seriesId);

    /**
     * 모든 활성 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findByIsActiveTrue();

    /**
     * 유형별 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findByType(EconomicIndicatorType type);

    /**
     * 데이터 소스별 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findBySource(DataSource source);

    /**
     * 활성 상태별 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findByIsActive(boolean isActive);

    /**
     * 제목으로 경제 지표 검색 (부분 일치, 대소문자 무시)
     */
    @Query("SELECT e FROM EconomicIndicatorEntity e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<EconomicIndicatorEntity> searchByTitle(@Param("keyword") String keyword);

    /**
     * 제목 또는 설명으로 경제 지표 검색
     */
    @Query("SELECT e FROM EconomicIndicatorEntity e WHERE " +
           "LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<EconomicIndicatorEntity> searchByTitleOrDescription(@Param("keyword") String keyword);

    /**
     * 유형과 데이터 소스로 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findByTypeAndSource(EconomicIndicatorType type, DataSource source);

    /**
     * 활성 상태이면서 특정 유형인 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findByIsActiveTrueAndType(EconomicIndicatorType type);

    /**
     * 활성 상태이면서 특정 데이터 소스인 경제 지표 조회
     */
    List<EconomicIndicatorEntity> findByIsActiveTrueAndSource(DataSource source);

    /**
     * 경제 지표 삭제
     */
    void deleteBySeriesId(String seriesId);

    /**
     * 시리즈 ID 존재 여부 확인
     */
    boolean existsBySeriesId(String seriesId);

    /**
     * 활성 지표 개수 조회
     */
    long countByIsActiveTrue();

    /**
     * 유형별 지표 개수 조회
     */
    long countByType(EconomicIndicatorType type);

    /**
     * 데이터 소스별 지표 개수 조회
     */
    long countBySource(DataSource source);
}