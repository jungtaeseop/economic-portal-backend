package com.portal.economicportalbackend.economicportal.adapter.out.persistence.mapper;

import com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity.EconomicIndicatorEntity;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicator;
import org.springframework.stereotype.Component;

/**
 * EconomicIndicator 도메인 모델과 JPA 엔티티 간의 매퍼
 */
@Component
public class EconomicIndicatorMapper {

    /**
     * 도메인 모델을 JPA 엔티티로 변환
     */
    public EconomicIndicatorEntity toEntity(EconomicIndicator domain) {
        if (domain == null) {
            return null;
        }

        return new EconomicIndicatorEntity(
            domain.getSeriesId(),
            domain.getTitle(),
            domain.getDescription(),
            domain.getType(),
            domain.getUnits(),
            domain.getFrequency(),
            domain.getLastUpdated(),
            domain.getSource(),
            domain.isActive()
        );
    }

    /**
     * JPA 엔티티를 도메인 모델로 변환
     */
    public EconomicIndicator toDomain(EconomicIndicatorEntity entity) {
        if (entity == null) {
            return null;
        }

        return new EconomicIndicator(
            entity.getSeriesId(),
            entity.getTitle(),
            entity.getDescription(),
            entity.getType(),
            entity.getUnits(),
            entity.getFrequency(),
            entity.getLastUpdated(),
            entity.getSource(),
            entity.isActive()
        );
    }
}