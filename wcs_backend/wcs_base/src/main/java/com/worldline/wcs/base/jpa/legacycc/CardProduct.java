package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_CARD_PRODUCT")
public class CardProduct {

    @Id
    @Column(name = "CARD_PDT_ID")
    private String cardProductId;

    @Column(name = "PDT_DESC", length = 30)
    private String pdtDesc;

    @Column(name = "IS_GOLD", length = 1)
    private String isGold;

    @Column(name = "IS_PLATINUM", length = 1)
    private String isPlatium;

    public String getCardProductId() {
        return cardProductId;
    }

    public void setCardProductId(String cardProductId) {
        this.cardProductId = cardProductId;
    }

    public String getPdtDesc() {
        return pdtDesc;
    }

    public void setPdtDesc(String pdtDesc) {
        this.pdtDesc = pdtDesc;
    }

    public String getIsGold() {
        return isGold;
    }

    public void setIsGold(String isGold) {
        this.isGold = isGold;
    }

    public String getIsPlatium() {
        return isPlatium;
    }

    public void setIsPlatium(String isPlatium) {
        this.isPlatium = isPlatium;
    }
}
