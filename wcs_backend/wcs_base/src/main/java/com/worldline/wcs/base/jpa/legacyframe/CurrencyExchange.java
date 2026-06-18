package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "CT_CURRENCY_EXCHANGE")
public class CurrencyExchange {

    @Id
    @Column(name = "ID", length = 10)
    private String id;

    @Column(name = "FROM_CURRENCY", nullable = false, length = 4)
    private String fromCurrency;

    @Column(name = "TO_CURRENCY", nullable = false, length = 4)
    private String toCurrency;

    @Column(name = "EXCHANGE_RATE", nullable = false, precision = 15, scale = 6)
    private BigDecimal exchangeRate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFromCurrency() {
        return fromCurrency;
    }

    public void setFromCurrency(String fromCurrency) {
        this.fromCurrency = fromCurrency;
    }

    public String getToCurrency() {
        return toCurrency;
    }

    public void setToCurrency(String toCurrency) {
        this.toCurrency = toCurrency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }
}
