package com.worldline.wcs.base.jpa.fieldcity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 鐪佷唤浠ｇ爜琛ㄣ€? */
@Entity
@Table(name = "STATE_CODE")
public class StateCode {

    @Id
    @Column(name = "STATE_CDE")
    private String stateCde;

    @Column(name = "STATE_NME")
    private String stateNme;

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }

    public String getStateNme() {
        return stateNme;
    }

    public void setStateNme(String stateNme) {
        this.stateNme = stateNme;
    }
}
