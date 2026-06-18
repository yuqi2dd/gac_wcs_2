package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_MODEL_NEW")
public class Model {

    @Id
    @Column(name = "MODEL_ID")
    private String modelId;

    @Column(name = "MODEL_TYPE_ID")
    private String modelTypeId;

    @Column(name = "MODEL_NAME")
    private String modelName;

    @Column(name = "MODEL_NAME_ENG")
    private String modelNameEng;

    @Column(name = "MODEL_URL")
    private String modelUrl;

    @Column(name = "MODEL_KEY")
    private String modelKey;

    @Column(name = "ICON")
    private String icon;

    public String getModelId() { return modelId; }
    public void setModelId(String modelId) { this.modelId = modelId; }
    public String getModelTypeId() { return modelTypeId; }
    public void setModelTypeId(String modelTypeId) { this.modelTypeId = modelTypeId; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getModelNameEng() { return modelNameEng; }
    public void setModelNameEng(String modelNameEng) { this.modelNameEng = modelNameEng; }
    public String getModelUrl() { return modelUrl; }
    public void setModelUrl(String modelUrl) { this.modelUrl = modelUrl; }
    public String getModelKey() { return modelKey; }
    public void setModelKey(String modelKey) { this.modelKey = modelKey; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
