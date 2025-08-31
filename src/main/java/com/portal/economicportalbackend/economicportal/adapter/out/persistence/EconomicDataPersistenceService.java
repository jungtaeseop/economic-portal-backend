package com.portal.economicportalbackend.economicportal.adapter.out.persistence;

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
import com.portal.economicportalbackend.economicportal.domain.model.DataSource;
import com.portal.economicportalbackend.economicportal.domain.model.DataStatus;
import com.portal.economicportalbackend.economicportal.domain.model.DataFrequency;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicatorType;
import com.portal.economicportalbackend.economicportal.application.port.out.DataPersistencePort;
import com.portal.economicportalbackend.economicportal.domain.repository.EconomicDataRepository;
import com.portal.economicportalbackend.economicportal.domain.repository.EconomicIndicatorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 데이터 영속성 어댑터
 * DataPersistencePort의 구현체로 API 응답을 도메인 모델로 변환하여 데이터베이스에 저장
 */
@Component
@Transactional
public class EconomicDataPersistenceService implements DataPersistencePort {

    private static final Logger logger = LoggerFactory.getLogger(EconomicDataPersistenceService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final EconomicDataRepository economicDataRepository;
    private final EconomicIndicatorRepository economicIndicatorRepository;

    @Autowired
    public EconomicDataPersistenceService(EconomicDataRepository economicDataRepository,
                                        EconomicIndicatorRepository economicIndicatorRepository) {
        this.economicDataRepository = economicDataRepository;
        this.economicIndicatorRepository = economicIndicatorRepository;
    }

    /**
     * FRED 시리즈 정보를 저장
     */
    public EconomicIndicator saveFredSeries(FredSeriesResponse response) {
        if (response == null || response.getSeries() == null || response.getSeries().isEmpty()) {
            throw new IllegalArgumentException("Invalid FRED series response");
        }

        var seriesData = response.getSeries().get(0);
        String seriesId = seriesData.getId();

        logger.info("Saving FRED series: {}", seriesId);

        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(seriesId);
        
        if (existingIndicator.isPresent()) {
            logger.info("Series {} already exists, updating last updated time", seriesId);
            // 기존 지표가 있는 경우 업데이트는 별도 메서드로 처리
            return existingIndicator.get();
        }

        EconomicIndicator indicator = new EconomicIndicator(
            seriesId,
            seriesData.getTitle(),
            seriesData.getNotes(),
            mapToEconomicIndicatorType(seriesData.getTitle()),
            seriesData.getUnits(),
            mapToDataFrequency(seriesData.getFrequency()),
            LocalDateTime.now(),
            DataSource.FRED,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * FRED 관측값 데이터를 저장
     */
    public List<EconomicData> saveFredObservations(String seriesId, FredObservationsResponse response) {
        if (response == null || response.getObservations() == null) {
            throw new IllegalArgumentException("Invalid FRED observations response");
        }

        logger.info("Saving {} FRED observations for series: {}", 
                   response.getObservations().size(), seriesId);

        List<EconomicData> economicDataList = new ArrayList<>();

        for (var observation : response.getObservations()) {
            try {
                LocalDate date = LocalDate.parse(observation.getDate(), DATE_FORMATTER);
                BigDecimal value = parseValue(observation.getValue());
                DataStatus status = determineDataStatus(observation.getValue());

                EconomicData economicData = new EconomicData(
                    seriesId,
                    date,
                    value,
                    status,
                    null // FRED에서는 일반적으로 노트가 없음
                );

                economicDataList.add(economicData);

            } catch (DateTimeParseException e) {
                logger.warn("Invalid date format in FRED observation: {} for series: {}", 
                           observation.getDate(), seriesId);
            } catch (Exception e) {
                logger.error("Error processing FRED observation for series: {}, date: {}", 
                            seriesId, observation.getDate(), e);
            }
        }

        return economicDataRepository.saveAll(economicDataList);
    }

    /**
     * Alpha Vantage 시계열 데이터를 저장 (주식 데이터)
     */
    public List<EconomicData> saveAlphaVantageTimeSeries(String symbol, AlphaVantageTimeSeriesResponse response) {
        if (response == null || response.getMetaData() == null || response.getFirstTimeSeries().isEmpty()) {
            throw new IllegalArgumentException("Invalid Alpha Vantage time series response");
        }

        logger.info("Saving Alpha Vantage time series data for symbol: {}", symbol);

        // 지표 정보 저장
        saveAlphaVantageIndicator(symbol, response.getMetaData());

        List<EconomicData> economicDataList = new ArrayList<>();
        Map<String, AlphaVantageTimeSeriesResponse.TimeSeriesData> timeSeries = response.getFirstTimeSeries();

        for (Map.Entry<String, AlphaVantageTimeSeriesResponse.TimeSeriesData> entry : timeSeries.entrySet()) {
            try {
                LocalDate date = LocalDate.parse(entry.getKey(), DATE_FORMATTER);
                var timeSeriesData = entry.getValue();

                // 종가를 메인 값으로 저장
                BigDecimal closeValue = parseValue(timeSeriesData.getClose());
                DataStatus status = determineDataStatus(timeSeriesData.getClose());

                EconomicData economicData = new EconomicData(
                    symbol,
                    date,
                    closeValue,
                    status,
                    String.format("O:%.2f H:%.2f L:%.2f V:%s", 
                                parseValue(timeSeriesData.getOpen()),
                                parseValue(timeSeriesData.getHigh()),
                                parseValue(timeSeriesData.getLow()),
                                timeSeriesData.getVolume())
                );

                economicDataList.add(economicData);

            } catch (DateTimeParseException e) {
                logger.warn("Invalid date format in Alpha Vantage data: {} for symbol: {}", 
                           entry.getKey(), symbol);
            } catch (Exception e) {
                logger.error("Error processing Alpha Vantage data for symbol: {}, date: {}", 
                            symbol, entry.getKey(), e);
            }
        }

        return economicDataRepository.saveAll(economicDataList);
    }

    /**
     * Alpha Vantage 경제 지표 데이터를 저장
     */
    public List<EconomicData> saveAlphaVantageEconomicIndicator(String indicatorName, 
                                                              AlphaVantageEconomicIndicatorResponse response) {
        if (response == null || response.getData() == null) {
            throw new IllegalArgumentException("Invalid Alpha Vantage economic indicator response");
        }

        logger.info("Saving Alpha Vantage economic indicator: {}", indicatorName);

        // 지표 정보 저장 (경제 지표용)
        saveAlphaVantageEconomicIndicatorInfo(indicatorName, response);

        List<EconomicData> economicDataList = new ArrayList<>();

        for (var dataPoint : response.getData()) {
            try {
                LocalDate date = LocalDate.parse(dataPoint.getDate(), DATE_FORMATTER);
                BigDecimal value = parseValue(dataPoint.getValue());
                DataStatus status = determineDataStatus(dataPoint.getValue());

                EconomicData economicData = new EconomicData(
                    indicatorName,
                    date,
                    value,
                    status,
                    null
                );

                economicDataList.add(economicData);

            } catch (DateTimeParseException e) {
                logger.warn("Invalid date format in Alpha Vantage economic data: {} for indicator: {}", 
                           dataPoint.getDate(), indicatorName);
            } catch (Exception e) {
                logger.error("Error processing Alpha Vantage economic data for indicator: {}, date: {}", 
                            indicatorName, dataPoint.getDate(), e);
            }
        }

        return economicDataRepository.saveAll(economicDataList);
    }

    /**
     * Alpha Vantage 주식 지표 정보 저장
     */
    private EconomicIndicator saveAlphaVantageIndicator(String symbol, 
                                                       AlphaVantageTimeSeriesResponse.MetaData metaData) {
        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(symbol);
        
        if (existingIndicator.isPresent()) {
            return existingIndicator.get();
        }

        EconomicIndicator indicator = new EconomicIndicator(
            symbol,
            String.format("%s - %s", symbol, metaData.getInformation()),
            metaData.getInformation(),
            EconomicIndicatorType.STOCK_PRICE,
            "USD",
            DataFrequency.DAILY,
            LocalDateTime.now(),
            DataSource.ALPHA_VANTAGE,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * Alpha Vantage 경제 지표 정보 저장
     */
    private EconomicIndicator saveAlphaVantageEconomicIndicatorInfo(String indicatorName, 
                                                                   AlphaVantageEconomicIndicatorResponse response) {
        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(indicatorName);
        
        if (existingIndicator.isPresent()) {
            return existingIndicator.get();
        }

        EconomicIndicator indicator = new EconomicIndicator(
            indicatorName,
            response.getName() != null ? response.getName() : indicatorName,
            generateDescription(indicatorName), // 설명 생성
            mapAlphaVantageToIndicatorType(indicatorName),
            response.getUnit() != null ? response.getUnit() : "Index",
            mapAlphaVantageToFrequency(response.getInterval()),
            LocalDateTime.now(),
            DataSource.ALPHA_VANTAGE,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * 지표명으로부터 설명 생성
     */
    private String generateDescription(String indicatorName) {
        if (indicatorName == null) return null;
        
        switch (indicatorName.toUpperCase()) {
            case "REAL_GDP":
                return "Real Gross Domestic Product - inflation-adjusted measure of the value of all goods and services produced";
            case "INFLATION":
                return "Consumer Price Index (CPI) - measure of inflation based on changes in the price of goods and services";
            case "UNEMPLOYMENT":
                return "Unemployment Rate - percentage of unemployed workers in the total labor force";
            case "FEDERAL_FUNDS_RATE":
                return "Federal Funds Rate - interest rate at which banks lend reserve balances to other banks overnight";
            case "CPI":
                return "Consumer Price Index - measure of the average change in prices paid by consumers";
            default:
                return String.format("Economic indicator: %s", indicatorName);
        }
    }

    /**
     * 문자열 값을 BigDecimal로 파싱
     */
    private BigDecimal parseValue(String valueStr) {
        if (valueStr == null || valueStr.trim().isEmpty() || ".".equals(valueStr)) {
            return null;
        }
        
        try {
            return new BigDecimal(valueStr.trim());
        } catch (NumberFormatException e) {
            logger.warn("Cannot parse value: {}", valueStr);
            return null;
        }
    }

    /**
     * 데이터 상태 결정
     */
    private DataStatus determineDataStatus(String valueStr) {
        if (valueStr == null || valueStr.trim().isEmpty() || ".".equals(valueStr)) {
            return DataStatus.NOT_AVAILABLE;
        }
        return DataStatus.AVAILABLE;
    }

    /**
     * FRED 시리즈 제목으로부터 경제 지표 유형 추정
     */
    private EconomicIndicatorType mapToEconomicIndicatorType(String title) {
        if (title == null) return EconomicIndicatorType.OTHER;
        
        String lowerTitle = title.toLowerCase();
        
        if (lowerTitle.contains("gdp") || lowerTitle.contains("gross domestic product")) {
            return EconomicIndicatorType.GDP;
        }
        if (lowerTitle.contains("inflation") || lowerTitle.contains("cpi") || lowerTitle.contains("consumer price")) {
            return EconomicIndicatorType.INFLATION;
        }
        if (lowerTitle.contains("unemployment") || lowerTitle.contains("employment")) {
            return EconomicIndicatorType.UNEMPLOYMENT;
        }
        if (lowerTitle.contains("interest rate") || lowerTitle.contains("federal funds")) {
            return EconomicIndicatorType.INTEREST_RATE;
        }
        
        return EconomicIndicatorType.OTHER;
    }

    /**
     * Alpha Vantage 지표명으로부터 경제 지표 유형 추정
     */
    private EconomicIndicatorType mapAlphaVantageToIndicatorType(String indicatorName) {
        if (indicatorName == null) return EconomicIndicatorType.OTHER;
        
        String lowerName = indicatorName.toLowerCase();
        
        if (lowerName.contains("gdp")) {
            return EconomicIndicatorType.GDP;
        }
        if (lowerName.contains("inflation") || lowerName.contains("cpi")) {
            return EconomicIndicatorType.INFLATION;
        }
        if (lowerName.contains("unemployment")) {
            return EconomicIndicatorType.UNEMPLOYMENT;
        }
        if (lowerName.contains("federal_funds") || lowerName.contains("interest")) {
            return EconomicIndicatorType.INTEREST_RATE;
        }
        
        return EconomicIndicatorType.OTHER;
    }

    /**
     * FRED 빈도를 DataFrequency로 매핑
     */
    private DataFrequency mapToDataFrequency(String frequency) {
        if (frequency == null) return DataFrequency.MONTHLY;
        
        switch (frequency.toLowerCase()) {
            case "d": case "daily": return DataFrequency.DAILY;
            case "w": case "weekly": return DataFrequency.WEEKLY;
            case "m": case "monthly": return DataFrequency.MONTHLY;
            case "q": case "quarterly": return DataFrequency.QUARTERLY;
            case "a": case "annual": case "yearly": return DataFrequency.ANNUAL;
            default: return DataFrequency.MONTHLY;
        }
    }

    /**
     * Alpha Vantage 인터벌을 DataFrequency로 매핑
     */
    private DataFrequency mapAlphaVantageToFrequency(String interval) {
        if (interval == null) return DataFrequency.MONTHLY;
        
        switch (interval.toLowerCase()) {
            case "daily": return DataFrequency.DAILY;
            case "weekly": return DataFrequency.WEEKLY;
            case "monthly": return DataFrequency.MONTHLY;
            case "quarterly": return DataFrequency.QUARTERLY;
            case "annual": case "yearly": return DataFrequency.ANNUAL;
            default: return DataFrequency.MONTHLY;
        }
    }

    /**
     * Finnhub 실시간 주식 시세 데이터를 저장
     */
    public EconomicData saveFinnhubQuote(String symbol, FinnhubQuoteResponse response) {
        if (response == null || response.getCurrentPrice() == null) {
            throw new IllegalArgumentException("Invalid Finnhub quote response");
        }

        logger.info("Saving Finnhub quote data for symbol: {}", symbol);

        // 지표 정보 저장
        saveFinnhubStockIndicator(symbol, response);

        EconomicData economicData = new EconomicData(
            symbol,
            LocalDate.now(),
            response.getCurrentPrice(),
            DataStatus.AVAILABLE,
            String.format("O:%.2f H:%.2f L:%.2f PC:%.2f CHG:%.2f",
                response.getOpenPrice(),
                response.getHighPrice(),
                response.getLowPrice(),
                response.getPreviousClose(),
                response.getChange())
        );

        return economicDataRepository.save(economicData);
    }

    /**
     * Finnhub 캔들스틱 데이터를 저장
     */
    public List<EconomicData> saveFinnhubCandles(String symbol, FinnhubCandleResponse response) {
        if (response == null || !response.isValid()) {
            throw new IllegalArgumentException("Invalid Finnhub candle response");
        }

        logger.info("Saving {} Finnhub candle data points for symbol: {}", 
                   response.getClosePrices().size(), symbol);

        // 지표 정보 저장
        saveFinnhubStockIndicatorFromCandles(symbol);

        List<EconomicData> economicDataList = new ArrayList<>();
        
        for (int i = 0; i < response.getClosePrices().size(); i++) {
            try {
                // 타임스탬프를 LocalDate로 변환 (Unix timestamp to LocalDate)
                Long timestamp = response.getTimestamps().get(i);
                LocalDate date = LocalDate.ofInstant(
                    java.time.Instant.ofEpochSecond(timestamp), 
                    java.time.ZoneOffset.UTC
                );
                BigDecimal closePrice = response.getClosePrices().get(i);
                
                if (closePrice != null && date != null) {
                    EconomicData economicData = new EconomicData(
                        symbol,
                        date,
                        closePrice,
                        DataStatus.AVAILABLE,
                        String.format("O:%.2f H:%.2f L:%.2f V:%d",
                            response.getOpenPrices().get(i),
                            response.getHighPrices().get(i),
                            response.getLowPrices().get(i),
                            response.getVolumes().get(i))
                    );
                    
                    economicDataList.add(economicData);
                }
            } catch (Exception e) {
                logger.error("Error processing Finnhub candle data for symbol: {}, index: {}", 
                           symbol, i, e);
            }
        }

        return economicDataRepository.saveAll(economicDataList);
    }

    /**
     * Finnhub 회사 프로필 정보를 지표로 저장
     */
    public EconomicIndicator saveFinnhubCompanyProfile(String symbol, FinnhubCompanyResponse response) {
        if (response == null || response.getName() == null) {
            throw new IllegalArgumentException("Invalid Finnhub company response");
        }

        logger.info("Saving Finnhub company profile for symbol: {}", symbol);

        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(symbol);
        
        if (existingIndicator.isPresent()) {
            // 기존 지표 업데이트
            EconomicIndicator indicator = existingIndicator.get();
            indicator = new EconomicIndicator(
                indicator.getSeriesId(),
                response.getName() + " (" + symbol + ")",
                String.format("Company: %s, Exchange: %s, Country: %s, Industry: %s", 
                    response.getName(), response.getExchange(), response.getCountry(), response.getFinnhubIndustry()),
                EconomicIndicatorType.STOCK_PRICE,
                response.getCurrency() != null ? response.getCurrency() : "USD",
                DataFrequency.DAILY,
                LocalDateTime.now(),
                DataSource.FINNHUB,
                true
            );
            return economicIndicatorRepository.save(indicator);
        }

        EconomicIndicator indicator = new EconomicIndicator(
            symbol,
            response.getName() + " (" + symbol + ")",
            String.format("Company: %s, Exchange: %s, Country: %s, Industry: %s", 
                response.getName(), response.getExchange(), response.getCountry(), response.getFinnhubIndustry()),
            EconomicIndicatorType.STOCK_PRICE,
            response.getCurrency() != null ? response.getCurrency() : "USD",
            DataFrequency.DAILY,
            LocalDateTime.now(),
            DataSource.FINNHUB,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * Finnhub 경제 지표 데이터를 저장
     */
    public List<EconomicData> saveFinnhubEconomicData(String indicatorCode, FinnhubEconomicDataResponse response) {
        if (response == null || !response.isValid()) {
            throw new IllegalArgumentException("Invalid Finnhub economic data response");
        }

        logger.info("Saving {} Finnhub economic data points for indicator: {}", 
                   response.getData().size(), indicatorCode);

        // 지표 정보 저장
        saveFinnhubEconomicIndicator(indicatorCode, response);

        List<EconomicData> economicDataList = new ArrayList<>();

        for (var dataPoint : response.getData()) {
            try {
                LocalDate date = parseFinnhubPeriod(dataPoint.getPeriod());
                BigDecimal value = dataPoint.getValue();
                
                if (value != null && date != null) {
                    EconomicData economicData = new EconomicData(
                        indicatorCode,
                        date,
                        value,
                        DataStatus.AVAILABLE,
                        null
                    );
                    
                    economicDataList.add(economicData);
                }
            } catch (Exception e) {
                logger.error("Error processing Finnhub economic data for indicator: {}, period: {}", 
                           indicatorCode, dataPoint.getPeriod(), e);
            }
        }

        return economicDataRepository.saveAll(economicDataList);
    }

    /**
     * Finnhub 주식 지표 정보 저장 (Quote 기반)
     */
    private EconomicIndicator saveFinnhubStockIndicator(String symbol, FinnhubQuoteResponse response) {
        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(symbol);
        
        if (existingIndicator.isPresent()) {
            return existingIndicator.get();
        }

        EconomicIndicator indicator = new EconomicIndicator(
            symbol,
            symbol + " Stock Price",
            "Real-time stock price from Finnhub",
            EconomicIndicatorType.STOCK_PRICE,
            "USD",
            DataFrequency.DAILY,
            LocalDateTime.now(),
            DataSource.FINNHUB,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * Finnhub 주식 지표 정보 저장 (Candles 기반)
     */
    private EconomicIndicator saveFinnhubStockIndicatorFromCandles(String symbol) {
        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(symbol);
        
        if (existingIndicator.isPresent()) {
            return existingIndicator.get();
        }

        EconomicIndicator indicator = new EconomicIndicator(
            symbol,
            symbol + " Stock Price (Historical)",
            "Historical stock price data from Finnhub",
            EconomicIndicatorType.STOCK_PRICE,
            "USD",
            DataFrequency.DAILY,
            LocalDateTime.now(),
            DataSource.FINNHUB,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * Finnhub 경제 지표 정보 저장
     */
    private EconomicIndicator saveFinnhubEconomicIndicator(String indicatorCode, FinnhubEconomicDataResponse response) {
        Optional<EconomicIndicator> existingIndicator = economicIndicatorRepository.findBySeriesId(indicatorCode);
        
        if (existingIndicator.isPresent()) {
            return existingIndicator.get();
        }

        EconomicIndicator indicator = new EconomicIndicator(
            indicatorCode,
            mapFinnhubCodeToTitle(indicatorCode),
            mapFinnhubCodeToDescription(indicatorCode),
            mapFinnhubCodeToIndicatorType(indicatorCode),
            mapFinnhubCodeToUnit(indicatorCode),
            mapFinnhubCodeToFrequency(indicatorCode),
            LocalDateTime.now(),
            DataSource.FINNHUB,
            true
        );

        return economicIndicatorRepository.save(indicator);
    }

    /**
     * Finnhub 기간 문자열을 LocalDate로 파싱
     */
    private LocalDate parseFinnhubPeriod(String period) {
        if (period == null || period.trim().isEmpty()) {
            return null;
        }
        
        try {
            // Finnhub는 보통 "YYYY-MM-DD" 또는 "YYYY-MM" 형식을 사용
            if (period.length() == 10) {
                return LocalDate.parse(period, DATE_FORMATTER);
            } else if (period.length() == 7) {
                return LocalDate.parse(period + "-01", DATE_FORMATTER);
            } else if (period.length() == 4) {
                return LocalDate.parse(period + "-01-01", DATE_FORMATTER);
            }
            return LocalDate.parse(period, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            logger.warn("Cannot parse Finnhub period: {}", period);
            return null;
        }
    }

    /**
     * Finnhub 지표 코드를 제목으로 매핑
     */
    private String mapFinnhubCodeToTitle(String code) {
        if (code == null) return "Unknown Economic Indicator";
        
        switch (code.toUpperCase()) {
            case "US-GDP": return "US Gross Domestic Product";
            case "US-UNRATE": return "US Unemployment Rate";
            case "US-CPI": return "US Consumer Price Index";
            case "US-FEDFUNDS": return "US Federal Funds Rate";
            case "US-INDPRO": return "US Industrial Production Index";
            case "US-RSALES": return "US Retail Sales";
            default: return code + " Economic Indicator";
        }
    }

    /**
     * Finnhub 지표 코드를 설명으로 매핑
     */
    private String mapFinnhubCodeToDescription(String code) {
        if (code == null) return null;
        
        switch (code.toUpperCase()) {
            case "US-GDP": 
                return "Real Gross Domestic Product - inflation-adjusted measure of the value of all goods and services produced";
            case "US-UNRATE": 
                return "Unemployment Rate - percentage of unemployed workers in the total labor force";
            case "US-CPI": 
                return "Consumer Price Index - measure of the average change in prices paid by consumers";
            case "US-FEDFUNDS": 
                return "Federal Funds Rate - interest rate at which banks lend reserve balances to other banks overnight";
            case "US-INDPRO": 
                return "Industrial Production Index - measures real output of manufacturing, mining, and utilities";
            case "US-RSALES": 
                return "Retail Sales - total receipts at stores that sell merchandise and related services to final consumers";
            default: 
                return String.format("Economic indicator from Finnhub: %s", code);
        }
    }

    /**
     * Finnhub 지표 코드를 경제 지표 유형으로 매핑
     */
    private EconomicIndicatorType mapFinnhubCodeToIndicatorType(String code) {
        if (code == null) return EconomicIndicatorType.OTHER;
        
        switch (code.toUpperCase()) {
            case "US-GDP": return EconomicIndicatorType.GDP;
            case "US-UNRATE": return EconomicIndicatorType.UNEMPLOYMENT;
            case "US-CPI": return EconomicIndicatorType.INFLATION;
            case "US-FEDFUNDS": return EconomicIndicatorType.INTEREST_RATE;
            case "US-INDPRO": return EconomicIndicatorType.OTHER;
            case "US-RSALES": return EconomicIndicatorType.OTHER;
            default: return EconomicIndicatorType.OTHER;
        }
    }

    /**
     * Finnhub 지표 코드를 단위로 매핑
     */
    private String mapFinnhubCodeToUnit(String code) {
        if (code == null) return "Index";
        
        switch (code.toUpperCase()) {
            case "US-GDP": return "Billions of Dollars";
            case "US-UNRATE": return "Percent";
            case "US-CPI": return "Index";
            case "US-FEDFUNDS": return "Percent";
            case "US-INDPRO": return "Index";
            case "US-RSALES": return "Millions of Dollars";
            default: return "Index";
        }
    }

    /**
     * Finnhub 지표 코드를 빈도로 매핑
     */
    private DataFrequency mapFinnhubCodeToFrequency(String code) {
        if (code == null) return DataFrequency.MONTHLY;
        
        switch (code.toUpperCase()) {
            case "US-GDP": return DataFrequency.QUARTERLY;
            case "US-UNRATE": return DataFrequency.MONTHLY;
            case "US-CPI": return DataFrequency.MONTHLY;
            case "US-FEDFUNDS": return DataFrequency.MONTHLY;
            case "US-INDPRO": return DataFrequency.MONTHLY;
            case "US-RSALES": return DataFrequency.MONTHLY;
            default: return DataFrequency.MONTHLY;
        }
    }
}