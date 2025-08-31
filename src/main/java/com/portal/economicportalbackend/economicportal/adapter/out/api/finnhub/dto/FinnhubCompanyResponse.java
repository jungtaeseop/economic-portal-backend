package com.portal.economicportalbackend.economicportal.adapter.out.api.finnhub.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Finnhub API 회사 프로필 응답 DTO
 */
public class FinnhubCompanyResponse {

    @JsonProperty("country")
    private String country;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("exchange")
    private String exchange;

    @JsonProperty("ipo")
    private String ipoDate;

    @JsonProperty("marketCapitalization")
    private BigDecimal marketCapitalization;

    @JsonProperty("name")
    private String name;

    @JsonProperty("phone")
    private String phone;

    @JsonProperty("shareOutstanding")
    private BigDecimal shareOutstanding;

    @JsonProperty("ticker")
    private String ticker;

    @JsonProperty("weburl")
    private String webUrl;

    @JsonProperty("logo")
    private String logo;

    @JsonProperty("finnhubIndustry")
    private String finnhubIndustry;

    // 기본 생성자
    public FinnhubCompanyResponse() {}

    // Getters and Setters
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getExchange() { return exchange; }
    public void setExchange(String exchange) { this.exchange = exchange; }

    public String getIpoDate() { return ipoDate; }
    public void setIpoDate(String ipoDate) { this.ipoDate = ipoDate; }

    public BigDecimal getMarketCapitalization() { return marketCapitalization; }
    public void setMarketCapitalization(BigDecimal marketCapitalization) { 
        this.marketCapitalization = marketCapitalization; 
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public BigDecimal getShareOutstanding() { return shareOutstanding; }
    public void setShareOutstanding(BigDecimal shareOutstanding) { 
        this.shareOutstanding = shareOutstanding; 
    }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public String getWebUrl() { return webUrl; }
    public void setWebUrl(String webUrl) { this.webUrl = webUrl; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public String getFinnhubIndustry() { return finnhubIndustry; }
    public void setFinnhubIndustry(String finnhubIndustry) { this.finnhubIndustry = finnhubIndustry; }

    @Override
    public String toString() {
        return "FinnhubCompanyResponse{" +
                "name='" + name + '\'' +
                ", ticker='" + ticker + '\'' +
                ", exchange='" + exchange + '\'' +
                ", country='" + country + '\'' +
                ", currency='" + currency + '\'' +
                ", marketCapitalization=" + marketCapitalization +
                '}';
    }
}