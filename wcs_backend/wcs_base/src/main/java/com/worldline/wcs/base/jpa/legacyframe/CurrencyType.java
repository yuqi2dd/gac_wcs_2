package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_CURRENCY_TYPE")
public class CurrencyType {

    @Id
    @Column(name = "CURRENCY_TYPE_ID", length = 3)
    private String currencyTypeId;

    @Column(name = "CURRENCY_TYPE_NAME", nullable = false, length = 30)
    private String currencyTypeName;

    @Column(name = "CURRENCY_TYPE_NAME_EN", length = 30)
    private String currencyTypeNameEn;

    @Column(name = "CURRENCY_TYPE_SYMBOL", nullable = false, length = 6)
    private String currencyTypeSymbol;

    public String getCurrencyTypeId() {
        return currencyTypeId;
    }

    public void setCurrencyTypeId(String currencyTypeId) {
        this.currencyTypeId = currencyTypeId;
    }

    public String getCurrencyTypeName() {
        return currencyTypeName;
    }

    public void setCurrencyTypeName(String currencyTypeName) {
        this.currencyTypeName = currencyTypeName;
    }

    public String getCurrencyTypeNameEn() {
        return currencyTypeNameEn;
    }

    public void setCurrencyTypeNameEn(String currencyTypeNameEn) {
        this.currencyTypeNameEn = currencyTypeNameEn;
    }

    public String getCurrencyTypeSymbol() {
        return currencyTypeSymbol;
    }

    public void setCurrencyTypeSymbol(String currencyTypeSymbol) {
        this.currencyTypeSymbol = currencyTypeSymbol;
    }
}
