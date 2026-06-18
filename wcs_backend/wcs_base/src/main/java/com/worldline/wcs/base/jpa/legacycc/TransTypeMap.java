package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_TRANS_TYPE_MAP")
public class TransTypeMap {

    @Id
    @Column(name = "MAP_ID", length = 10)
    private String mapId;

    @Column(name = "TRANS_CODE_ID", nullable = false, length = 4)
    private String transCodeId;

    @Column(name = "TRANS_CODE_ID_O", length = 4)
    private String transCodeIdO;

    public String getMapId() {
        return mapId;
    }

    public void setMapId(String mapId) {
        this.mapId = mapId;
    }

    public String getTransCodeId() {
        return transCodeId;
    }

    public void setTransCodeId(String transCodeId) {
        this.transCodeId = transCodeId;
    }

    public String getTransCodeIdO() {
        return transCodeIdO;
    }

    public void setTransCodeIdO(String transCodeIdO) {
        this.transCodeIdO = transCodeIdO;
    }
}
