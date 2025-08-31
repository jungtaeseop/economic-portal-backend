package com.portal.economicportalbackend.economicportal.application.port.out;

import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredObservationsResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageTimeSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageEconomicIndicatorResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubQuoteResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCandleResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubCompanyResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto.FinnhubEconomicDataResponse;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicData;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicator;

import java.util.List;

/**
 * 데이터 영속성 포트 (출력 포트)
 * 데이터베이스에 데이터를 저장하는 인터페이스
 */
public interface DataPersistencePort {
    
    // FRED 데이터 저장
    EconomicIndicator saveFredSeries(FredSeriesResponse response);
    List<EconomicData> saveFredObservations(String seriesId, FredObservationsResponse response);
    
    // Alpha Vantage 데이터 저장
    List<EconomicData> saveAlphaVantageTimeSeries(String symbol, AlphaVantageTimeSeriesResponse response);
    List<EconomicData> saveAlphaVantageEconomicIndicator(String indicatorName, AlphaVantageEconomicIndicatorResponse response);
    
    // Finnhub 데이터 저장
    EconomicData saveFinnhubQuote(String symbol, FinnhubQuoteResponse response);
    List<EconomicData> saveFinnhubCandles(String symbol, FinnhubCandleResponse response);
    EconomicIndicator saveFinnhubCompanyProfile(String symbol, FinnhubCompanyResponse response);
    List<EconomicData> saveFinnhubEconomicData(String indicatorCode, FinnhubEconomicDataResponse response);
}