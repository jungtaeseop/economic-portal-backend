package com.portal.economicportalbackend.economicportal.adapter.out.persistence.repository;

import com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity.EconomicDataEntity;
import com.portal.economicportalbackend.economicportal.domain.model.DataStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 경제 데이터 JPA Repository
 */
@Repository
public interface JpaEconomicDataRepository extends JpaRepository<EconomicDataEntity, Long> {

    /**
     * 시리즈 ID와 날짜로 경제 데이터 조회
     */
    Optional<EconomicDataEntity> findBySeriesIdAndDate(String seriesId, LocalDate date);

    /**
     * 시리즈 ID로 모든 경제 데이터 조회 (날짜 역순)
     */
    List<EconomicDataEntity> findBySeriesIdOrderByDateDesc(String seriesId);

    /**
     * 시리즈 ID와 날짜 범위로 경제 데이터 조회
     */
    List<EconomicDataEntity> findBySeriesIdAndDateBetweenOrderByDateDesc(
            String seriesId, LocalDate startDate, LocalDate endDate);

    /**
     * 시리즈 ID의 최신 데이터 조회
     */
    @Query("SELECT e FROM EconomicDataEntity e WHERE e.seriesId = :seriesId ORDER BY e.date DESC LIMIT 1")
    Optional<EconomicDataEntity> findLatestBySeriesId(@Param("seriesId") String seriesId);

    /**
     * 시리즈 ID의 지정된 개수만큼 최신 데이터 조회
     */
    @Query("SELECT e FROM EconomicDataEntity e WHERE e.seriesId = :seriesId ORDER BY e.date DESC LIMIT :limit")
    List<EconomicDataEntity> findLatestBySeriesIdWithLimit(@Param("seriesId") String seriesId, 
                                                           @Param("limit") int limit);

    /**
     * 상태별 경제 데이터 조회
     */
    List<EconomicDataEntity> findByStatus(DataStatus status);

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

    /**
     * 시리즈 ID로 데이터 존재 여부 확인
     */
    boolean existsBySeriesId(String seriesId);

    /**
     * 시리즈 ID와 날짜로 데이터 존재 여부 확인
     */
    boolean existsBySeriesIdAndDate(String seriesId, LocalDate date);
}