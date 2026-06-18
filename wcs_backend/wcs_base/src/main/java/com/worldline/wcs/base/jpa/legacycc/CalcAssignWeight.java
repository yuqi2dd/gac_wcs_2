package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@IdClass(CalcAssignWeightId.class)
@Table(name = "PM_CALC_ASSIGN_WEIGHT")
public class CalcAssignWeight {

    @Id
    @Column(name = "BRANCH", length = 4)
    private String branch;

    @Id
    @Column(name = "HAND")
    private Integer hand;

    @Id
    @Column(name = "ASSIGN_HAND")
    private Integer assignHand;

    @Column(name = "CALC_WEIGHT")
    private BigDecimal calcWeight;

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Integer getHand() {
        return hand;
    }

    public void setHand(Integer hand) {
        this.hand = hand;
    }

    public Integer getAssignHand() {
        return assignHand;
    }

    public void setAssignHand(Integer assignHand) {
        this.assignHand = assignHand;
    }

    public BigDecimal getCalcWeight() {
        return calcWeight;
    }

    public void setCalcWeight(BigDecimal calcWeight) {
        this.calcWeight = calcWeight;
    }
}
