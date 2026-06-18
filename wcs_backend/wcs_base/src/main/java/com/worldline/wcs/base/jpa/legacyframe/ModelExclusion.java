package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(ModelExclusionId.class)
@Table(name = "SM_MODEL_EXCLUSION")
public class ModelExclusion {

    @Id
    @Column(name = "MODEL_ID", length = 10)
    private String modelId;

    @Id
    @Column(name = "EXCLUDE_MODEL_ID", length = 10)
    private String excludeModelId;

    @Column(name = "EXCLUDE_MODEL_ID", nullable = false, length = 10)
    private String modelByExcludeModelId;

    @Column(name = "MODEL_ID", nullable = false, length = 10)
    private String modelByModelId;

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public String getExcludeModelId() {
        return excludeModelId;
    }

    public void setExcludeModelId(String excludeModelId) {
        this.excludeModelId = excludeModelId;
    }

    public String getModelByExcludeModelId() {
        return modelByExcludeModelId;
    }

    public void setModelByExcludeModelId(String modelByExcludeModelId) {
        this.modelByExcludeModelId = modelByExcludeModelId;
    }

    public String getModelByModelId() {
        return modelByModelId;
    }

    public void setModelByModelId(String modelByModelId) {
        this.modelByModelId = modelByModelId;
    }
}
