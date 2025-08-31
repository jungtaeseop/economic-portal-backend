package com.portal.economicportalbackend.economicportal.domain.model;

/**
 * 데이터 소스 열거형
 */
public enum DataSource {
    
    FRED("Federal Reserve Economic Data", "https://fred.stlouisfed.org/"),
    ALPHA_VANTAGE("Alpha Vantage", "https://www.alphavantage.co/"),
    FINNHUB("Finnhub", "https://finnhub.io/"),
    INTERNAL("내부 데이터", "");

    private final String name;
    private final String url;

    DataSource(String name, String url) {
        this.name = name;
        this.url = url;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    @Override
    public String toString() {
        return name;
    }
}