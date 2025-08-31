package com.portal.economicportalbackend.economicportal.application.port.out;

import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredObservationsResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageTimeSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageEconomicIndicatorResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubQuoteResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCandleResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCompanyResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubEconomicDataResponse;

import java.time.LocalDate;

/**
 * 외부 데이터 소스 포트 (출력 포트)
 * 외부 API로부터 데이터를 가져오는 인터페이스
 */
public interface ExternalDataPort {
    
    // FRED API 관련 메서드
    FredSeriesResponse getFredSeries(String seriesId);
    FredObservationsResponse getFredObservations(String seriesId);
    FredObservationsResponse getFredObservations(String seriesId, LocalDate startDate, LocalDate endDate);
    
    // Alpha Vantage API 관련 메서드
    AlphaVantageTimeSeriesResponse getAlphaVantageTimeSeries(String symbol);
    AlphaVantageEconomicIndicatorResponse getAlphaVantageEconomicIndicator(String indicatorType);
    
    // Finnhub API 관련 메서드
    FinnhubQuoteResponse getFinnhubQuote(String symbol);
    FinnhubCandleResponse getFinnhubRecentCandles(String symbol);
    FinnhubCandleResponse getFinnhubCandles(String symbol, LocalDate startDate, LocalDate endDate);
    FinnhubCompanyResponse getFinnhubCompanyProfile(String symbol);
    FinnhubEconomicDataResponse getFinnhubEconomicData(String indicatorCode);
}