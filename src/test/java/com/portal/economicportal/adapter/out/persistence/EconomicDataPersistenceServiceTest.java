package com.portal.economicportal.adapter.out.persistence;

import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredObservationsResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.fred.dto.FredSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageTimeSeriesResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.api.alphavantage.dto.AlphaVantageEconomicIndicatorResponse;
import com.portal.economicportalbackend.economicportal.adapter.out.persistence.EconomicDataPersistenceService;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicData;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicator;
import com.portal.economicportalbackend.economicportal.domain.model.DataSource;
import com.portal.economicportalbackend.economicportal.domain.model.DataStatus;
import com.portal.economicportalbackend.economicportal.domain.model.DataFrequency;
import com.portal.economicportalbackend.economicportal.domain.model.EconomicIndicatorType;
import com.portal.economicportalbackend.economicportal.domain.repository.EconomicDataRepository;
import com.portal.economicportalbackend.economicportal.domain.repository.EconomicIndicatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EconomicDataPersistenceServiceTest {

    @Mock
    private EconomicDataRepository economicDataRepository;

    @Mock
    private EconomicIndicatorRepository economicIndicatorRepository;

    @InjectMocks
    private EconomicDataPersistenceService persistenceService;

    private FredSeriesResponse fredSeriesResponse;
    private FredObservationsResponse fredObservationsResponse;
    private AlphaVantageTimeSeriesResponse alphaVantageTimeSeriesResponse;
    private AlphaVantageEconomicIndicatorResponse alphaVantageEconomicResponse;

    @BeforeEach
    void setUp() {
        setupFredSeriesResponse();
        setupFredObservationsResponse();
        setupAlphaVantageTimeSeriesResponse();
        setupAlphaVantageEconomicResponse();
    }

    @Test
    void saveFredSeries_ShouldSaveNewIndicator_WhenNotExists() {
        // Given
        when(economicIndicatorRepository.findBySeriesId("GDP")).thenReturn(Optional.empty());
        when(economicIndicatorRepository.save(any(EconomicIndicator.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        EconomicIndicator result = persistenceService.saveFredSeries(fredSeriesResponse);

        // Then
        assertNotNull(result);
        assertEquals("GDP", result.getSeriesId());
        assertEquals("Gross Domestic Product", result.getTitle());
        assertEquals(DataSource.FRED, result.getSource());
        assertEquals(EconomicIndicatorType.GDP, result.getType());
        assertTrue(result.isActive());

        verify(economicIndicatorRepository).findBySeriesId("GDP");
        verify(economicIndicatorRepository).save(any(EconomicIndicator.class));
    }

    @Test
    void saveFredSeries_ShouldReturnExistingIndicator_WhenExists() {
        // Given
        EconomicIndicator existingIndicator = new EconomicIndicator(
            "GDP", "Existing GDP", "Description", EconomicIndicatorType.GDP,
            "Billions", DataFrequency.QUARTERLY, LocalDateTime.now(), DataSource.FRED, true
        );
        when(economicIndicatorRepository.findBySeriesId("GDP")).thenReturn(Optional.of(existingIndicator));

        // When
        EconomicIndicator result = persistenceService.saveFredSeries(fredSeriesResponse);

        // Then
        assertEquals(existingIndicator, result);
        verify(economicIndicatorRepository).findBySeriesId("GDP");
        verify(economicIndicatorRepository, never()).save(any());
    }

    @Test
    void saveFredObservations_ShouldSaveAllValidObservations() {
        // Given
        when(economicDataRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<EconomicData> result = persistenceService.saveFredObservations("GDP", fredObservationsResponse);

        // Then
        assertEquals(2, result.size());
        
        EconomicData firstData = result.get(0);
        assertEquals("GDP", firstData.getSeriesId());
        assertEquals(LocalDate.of(2023, 12, 1), firstData.getDate());
        assertEquals(new BigDecimal("25000.5"), firstData.getValue());
        assertEquals(DataStatus.AVAILABLE, firstData.getStatus());

        EconomicData secondData = result.get(1);
        assertEquals("GDP", secondData.getSeriesId());
        assertEquals(LocalDate.of(2023, 11, 1), secondData.getDate());
        assertNull(secondData.getValue());
        assertEquals(DataStatus.NOT_AVAILABLE, secondData.getStatus());

        verify(economicDataRepository).saveAll(any());
    }

    @Test
    void saveAlphaVantageTimeSeries_ShouldSaveStockData() {
        // Given
        when(economicIndicatorRepository.findBySeriesId("AAPL")).thenReturn(Optional.empty());
        when(economicIndicatorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(economicDataRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<EconomicData> result = persistenceService.saveAlphaVantageTimeSeries("AAPL", alphaVantageTimeSeriesResponse);

        // Then
        assertEquals(2, result.size());
        
        EconomicData firstData = result.get(0);
        assertEquals("AAPL", firstData.getSeriesId());
        assertEquals(LocalDate.of(2023, 12, 1), firstData.getDate());
        assertEquals(new BigDecimal("150.25"), firstData.getValue()); // Close price
        assertTrue(firstData.getNotes().contains("O:148.50")); // Open price in notes

        verify(economicIndicatorRepository).save(any());
        verify(economicDataRepository).saveAll(any());
    }

    @Test
    void saveAlphaVantageEconomicIndicator_ShouldSaveEconomicData() {
        // Given
        when(economicIndicatorRepository.findBySeriesId("REAL_GDP")).thenReturn(Optional.empty());
        when(economicIndicatorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(economicDataRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<EconomicData> result = persistenceService.saveAlphaVantageEconomicIndicator("REAL_GDP", alphaVantageEconomicResponse);

        // Then
        assertEquals(2, result.size());
        
        EconomicData firstData = result.get(0);
        assertEquals("REAL_GDP", firstData.getSeriesId());
        assertEquals(LocalDate.of(2023, 1, 1), firstData.getDate());
        assertEquals(new BigDecimal("25000"), firstData.getValue());

        verify(economicIndicatorRepository).save(any());
        verify(economicDataRepository).saveAll(any());
    }

    @Test
    void saveFredSeries_ShouldThrowException_WhenInvalidResponse() {
        // Given
        FredSeriesResponse invalidResponse = new FredSeriesResponse();
        invalidResponse.setSeries(null);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            persistenceService.saveFredSeries(invalidResponse);
        });
    }

    @Test
    void saveFredObservations_ShouldThrowException_WhenInvalidResponse() {
        // Given
        FredObservationsResponse invalidResponse = new FredObservationsResponse();
        invalidResponse.setObservations(null);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            persistenceService.saveFredObservations("GDP", invalidResponse);
        });
    }

    private void setupFredSeriesResponse() {
        fredSeriesResponse = new FredSeriesResponse();
        FredSeriesResponse.FredSeries series = new FredSeriesResponse.FredSeries();
        series.setId("GDP");
        series.setTitle("Gross Domestic Product");
        series.setNotes("GDP measures the total economic output");
        series.setUnits("Billions of Dollars");
        series.setFrequency("Quarterly");
        fredSeriesResponse.setSeries(Arrays.asList(series));
    }

    private void setupFredObservationsResponse() {
        fredObservationsResponse = new FredObservationsResponse();
        
        FredObservationsResponse.FredObservation obs1 = new FredObservationsResponse.FredObservation();
        obs1.setDate("2023-12-01");
        obs1.setValue("25000.5");

        FredObservationsResponse.FredObservation obs2 = new FredObservationsResponse.FredObservation();
        obs2.setDate("2023-11-01");
        obs2.setValue("."); // Missing value

        fredObservationsResponse.setObservations(Arrays.asList(obs1, obs2));
    }

    private void setupAlphaVantageTimeSeriesResponse() {
        alphaVantageTimeSeriesResponse = new AlphaVantageTimeSeriesResponse();
        
        // Meta Data
        AlphaVantageTimeSeriesResponse.MetaData metaData = new AlphaVantageTimeSeriesResponse.MetaData();
        metaData.setInformation("Daily Prices (open, high, low, close) and Volumes");
        metaData.setSymbol("AAPL");
        alphaVantageTimeSeriesResponse.setMetaData(metaData);

        // Time Series Data
        Map<String, AlphaVantageTimeSeriesResponse.TimeSeriesData> timeSeries = new LinkedHashMap<>();
        
        AlphaVantageTimeSeriesResponse.TimeSeriesData data1 = new AlphaVantageTimeSeriesResponse.TimeSeriesData();
        data1.setOpen("148.50");
        data1.setHigh("152.00");
        data1.setLow("147.25");
        data1.setClose("150.25");
        data1.setVolume("1000000");
        timeSeries.put("2023-12-01", data1);

        AlphaVantageTimeSeriesResponse.TimeSeriesData data2 = new AlphaVantageTimeSeriesResponse.TimeSeriesData();
        data2.setOpen("149.00");
        data2.setHigh("151.50");
        data2.setLow("146.75");
        data2.setClose("148.75");
        data2.setVolume("1200000");
        timeSeries.put("2023-11-30", data2);

        alphaVantageTimeSeriesResponse.setTimeSeriesData("Time Series (Daily)", timeSeries);
    }

    private void setupAlphaVantageEconomicResponse() {
        alphaVantageEconomicResponse = new AlphaVantageEconomicIndicatorResponse();
        alphaVantageEconomicResponse.setName("Real Gross Domestic Product");
        alphaVantageEconomicResponse.setInterval("annual");
        alphaVantageEconomicResponse.setUnit("Billions of Chained 2012 Dollars");

        AlphaVantageEconomicIndicatorResponse.EconomicIndicatorData data1 = 
            new AlphaVantageEconomicIndicatorResponse.EconomicIndicatorData();
        data1.setDate("2023-01-01");
        data1.setValue("25000");

        AlphaVantageEconomicIndicatorResponse.EconomicIndicatorData data2 = 
            new AlphaVantageEconomicIndicatorResponse.EconomicIndicatorData();
        data2.setDate("2022-01-01");
        data2.setValue("24500");

        alphaVantageEconomicResponse.setData(Arrays.asList(data1, data2));
    }
}