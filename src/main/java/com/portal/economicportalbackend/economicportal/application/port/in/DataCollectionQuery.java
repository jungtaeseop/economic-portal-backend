package com.portal.economicportalbackend.economicportal.application.port.in;

import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase.DataCollectionResult;
import com.portal.economicportalbackend.economicportal.application.service.DataCollectionUseCase.DataCollectionStatus;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 데이터 수집 조회 포트 (입력 포트)
 * 데이터 수집 상태 및 이력 조회와 관련된 쿼리들을 정의
 */
public interface DataCollectionQuery {
    
    /**
     * 데이터 수집 이력 조회
     */
    CompletableFuture<List<DataCollectionResult>> getCollectionHistory();
    
    /**
     * 데이터 수집 서비스 상태 조회
     */
    CompletableFuture<DataCollectionStatus> getCollectionStatus();
}