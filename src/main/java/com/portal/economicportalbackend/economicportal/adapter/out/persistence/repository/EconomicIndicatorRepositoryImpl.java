package com.portal.economicportalbackend.economicportal.adapter.out.persistence.repository;

import com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity.EconomicIndicatorEntity;
import com.portal.economicportalbackend.economicportal.adapter.out.persistence.mapper.EconomicIndicatorMapper;
import com.portal.economicportalbackend.economicportal.domain.model.DataSource;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicator;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicatorType;
import com.portal.economicportalbackend.economicportal.domain.repository.EconomicIndicatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * EconomicIndicatorRepository 도메인 인터페이스 구현체
 */
@Repository
public class EconomicIndicatorRepositoryImpl implements EconomicIndicatorRepository {

    private final JpaEconomicIndicatorRepository jpaRepository;
    private final EconomicIndicatorMapper mapper;

    @Autowired
    public EconomicIndicatorRepositoryImpl(JpaEconomicIndicatorRepository jpaRepository, 
                                          EconomicIndicatorMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public EconomicIndicator save(EconomicIndicator indicator) {
        EconomicIndicatorEntity entity = mapper.toEntity(indicator);
        EconomicIndicatorEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<EconomicIndicator> findBySeriesId(String seriesId) {
        return jpaRepository.findBySeriesId(seriesId)
                .map(mapper::toDomain);
    }

    @Override
    public List<EconomicIndicator> findAllActive() {
        return jpaRepository.findByIsActiveTrue().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EconomicIndicator> findByType(EconomicIndicatorType type) {
        return jpaRepository.findByType(type).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EconomicIndicator> findBySource(DataSource source) {
        return jpaRepository.findBySource(source).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<EconomicIndicator> searchByTitle(String keyword) {
        return jpaRepository.searchByTitle(keyword).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteBySeriesId(String seriesId) {
        jpaRepository.deleteBySeriesId(seriesId);
    }

    @Override
    public boolean existsBySeriesId(String seriesId) {
        return jpaRepository.existsBySeriesId(seriesId);
    }
}