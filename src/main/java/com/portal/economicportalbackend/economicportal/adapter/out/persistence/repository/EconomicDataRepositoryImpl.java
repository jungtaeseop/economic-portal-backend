package com.portal.economicportalbackend.economicportal.adapter.out.persistence.repository;

import com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity.EconomicDataEntity;
import com.portal.economicportalbackend.economicportal.adapter.out.persistence.mapper.EconomicDataMapper;
import com.portal.economicportalbackend.economicportal.domain.model.DataStatus;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicData;
import com.portal.economicportalbackend.economicportal.domain.repository.EconomicDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * EconomicDataRepository 도메인 인터페이스 구현체
 */
@Repository
public class EconomicDataRepositoryImpl implements EconomicDataRepository {

    private final JpaEconomicDataRepository jpaRepository;
    private final EconomicDataMapper mapper;

    @Autowired
    public EconomicDataRepositoryImpl(JpaEconomicDataRepository jpaRepository, 
                                     EconomicDataMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public EconomicData save(EconomicData data) {
        EconomicDataEntity entity = mapper.toEntity(data);
        EconomicDataEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public List<EconomicData> saveAll(List<EconomicData> dataList) {
        List<EconomicDataEntity> entities = dataList.stream()
                .map(mapper::toEntity)
                .collect(Collectors.toList());
        
        List<EconomicDataEntity> savedEntities = jpaRepository.saveAll(entities);
        
        return savedEntities.stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<EconomicData> findBySeriesIdAndDate(String seriesId, LocalDate date) {
        return jpaRepository.findBySeriesIdAndDate(seriesId, date)
                .map(mapper::toDomain);
    }

    @Override
    public List<EconomicData> findBySeriesIdOrderByDateDesc(String seriesId) {
        return jpaRepository.findBySeriesIdOrderByDateDesc(seriesId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EconomicData> findBySeriesIdAndDateBetween(String seriesId, LocalDate startDate, LocalDate endDate) {
        return jpaRepository.findBySeriesIdAndDateBetweenOrderByDateDesc(seriesId, startDate, endDate).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<EconomicData> findLatestBySeriesId(String seriesId) {
        return jpaRepository.findLatestBySeriesId(seriesId)
                .map(mapper::toDomain);
    }

    @Override
    public List<EconomicData> findLatestBySeriesId(String seriesId, int limit) {
        return jpaRepository.findLatestBySeriesIdWithLimit(seriesId, limit).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EconomicData> findByStatus(DataStatus status) {
        return jpaRepository.findByStatus(status).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countBySeriesIdAndDateAfter(String seriesId, LocalDate date) {
        return jpaRepository.countBySeriesIdAndDateAfter(seriesId, date);
    }

    @Override
    public void deleteBySeriesIdAndDate(String seriesId, LocalDate date) {
        jpaRepository.deleteBySeriesIdAndDate(seriesId, date);
    }

    @Override
    public void deleteAllBySeriesId(String seriesId) {
        jpaRepository.deleteAllBySeriesId(seriesId);
    }
}