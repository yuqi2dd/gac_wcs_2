package com.worldline.wcs.web.bizparameters.csuserarea;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_CSUSER_AREA")
public class CsUserArea {

    @EmbeddedId
    private CsUserAreaId id;

    public CsUserAreaId getId() {
        return id;
    }

    public void setId(CsUserAreaId id) {
        this.id = id;
    }
}
