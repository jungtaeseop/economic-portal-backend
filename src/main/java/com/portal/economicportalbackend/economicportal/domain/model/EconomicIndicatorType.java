package com.portal.economicportalbackend.economicportal.domain.model;

/**
 * 경제 지표 유형 열거형
 */
public enum EconomicIndicatorType {
    
    // 거시경제 지표
    GDP("국내총생산"),
    INFLATION("인플레이션"),
    UNEMPLOYMENT("실업률"),
    INTEREST_RATE("금리"),
    EXCHANGE_RATE("환율"),
    
    // 금융시장 지표
    STOCK_INDEX("주가지수"),
    STOCK_PRICE("주식가격"),
    BOND_YIELD("채권수익률"),
    COMMODITY_PRICE("원자재가격"),
    
    // 경제활동 지표
    INDUSTRIAL_PRODUCTION("산업생산"),
    RETAIL_SALES("소매판매"),
    HOUSING_DATA("주택관련"),
    EMPLOYMENT("고용관련"),
    
    // 금융정책 지표
    MONETARY_POLICY("통화정책"),
    FISCAL_POLICY("재정정책"),
    
    // 기타
    OTHER("기타");

    private final String description;

    EconomicIndicatorType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}