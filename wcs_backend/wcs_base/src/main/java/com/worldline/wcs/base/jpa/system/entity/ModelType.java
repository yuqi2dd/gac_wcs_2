package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_MODEL_TYPE")
public class ModelType {

    @Id
    @Column(name = "MODEL_TYPE_ID")
    private String modelTypeId;

    @Column(name = "MODELTYPE_NAME")
    private String modeltypeName;

    @Column(name = "MODELTYPE_NAME_EN")
    private String modeltypeNameEn;

    @Column(name = "ISVALID")
    private String isvalid;

    @Column(name = "ICON")
    private String icon;

    @Column(name = "SORT")
    private Integer sort;

    public String getModelTypeId() { return modelTypeId; }
    public void setModelTypeId(String modelTypeId) { this.modelTypeId = modelTypeId; }
    public String getModeltypeName() { return modeltypeName; }
    public void setModeltypeName(String modeltypeName) { this.modeltypeName = modeltypeName; }
    public String getModeltypeNameEn() { return modeltypeNameEn; }
    public void setModeltypeNameEn(String modeltypeNameEn) { this.modeltypeNameEn = modeltypeNameEn; }
    public String getIsvalid() { return isvalid; }
    public void setIsvalid(String isvalid) { this.isvalid = isvalid; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
}
