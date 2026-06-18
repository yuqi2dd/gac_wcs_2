package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_APPLY_CARDNO")
public class ChannelApplyCard {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "ACTION_APPLY_ID", nullable = false)
    private Long applyId;

    @Column(name = "CARDNBR", nullable = false, length = 19)
    private String cardNbr;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getApplyId() {
        return applyId;
    }

    public void setApplyId(Long applyId) {
        this.applyId = applyId;
    }

    public String getCardNbr() {
        return cardNbr;
    }

    public void setCardNbr(String cardNbr) {
        this.cardNbr = cardNbr;
    }

}
