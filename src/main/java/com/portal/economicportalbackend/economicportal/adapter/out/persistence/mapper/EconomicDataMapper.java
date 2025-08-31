package com.portal.economicportalbackend.economicportal.adapter.out.persistence.mapper;

import com.portal.economicportalbackend.economicportal.adapter.out.persistence.entity.EconomicDataEntity;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicData;
import org.springframework.stereotype.Component;

/**
 * EconomicData 도메인 모델과 JPA 엔티티 간의 매퍼
 */
@Component
public class EconomicDataMapper {

    /**
     * 도메인 모델을 JPA 엔티티로 변환
     */
    public EconomicDataEntity toEntity(EconomicData domain) {
        if (domain == null) {
            return null;
        }

        return new EconomicDataEntity(
            domain.getSeriesId(),
            domain.getDate(),
            domain.getValue(),
            domain.getStatus(),
            domain.getNotes()
        );
    }

    /**
     * JPA 엔티티를 도메인 모델로 변환
     */
    public EconomicData toDomain(EconomicDataEntity entity) {
        if (entity == null) {
            return null;
        }

        return new EconomicData(
            entity.getSeriesId(),
            entity.getDate(),
            entity.getValue(),
            entity.getStatus(),
            entity.getNotes()
        );
    }
}