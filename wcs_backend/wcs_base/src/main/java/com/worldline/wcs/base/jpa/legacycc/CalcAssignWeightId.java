package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Objects;

public class CalcAssignWeightId implements Serializable {

    private String branch;
    private Integer hand;
    private Integer assignHand;

    public CalcAssignWeightId() {
    }
    public String getBranch() {        return branch;    }    public void setBranch(String branch) {        this.branch = branch;    }    public Integer getHand() {        return hand;    }    public void setHand(Integer hand) {        this.hand = hand;    }    public Integer getAssignHand() {        return assignHand;    }    public void setAssignHand(Integer assignHand) {        this.assignHand = assignHand;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CalcAssignWeightId that)) {
            return false;
        }
        return Objects.equals(branch, that.branch) && Objects.equals(hand, that.hand) && Objects.equals(assignHand, that.assignHand);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branch, hand, assignHand);
    }
}
