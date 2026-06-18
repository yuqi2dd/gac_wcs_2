package com.worldline.wcs.base.jpa.collectioncode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_COLLECTIONCODE_MAP")
public class CollectionCodeMap {

    @Id
    @Column(name = "ID", length = 20)
    private String id;

    @Column(name = "CODE", length = 20)
    private String code;

    @Column(name = "COLLECTION_CODE_ID", length = 8)
    private String collectionCodeId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCollectionCodeId() {
        return collectionCodeId;
    }

    public void setCollectionCodeId(String collectionCodeId) {
        this.collectionCodeId = collectionCodeId;
    }
}
