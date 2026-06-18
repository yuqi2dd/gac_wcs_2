package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Objects;

public class ModelExclusionId implements Serializable {

    private String modelId;
    private String excludeModelId;

    public ModelExclusionId() {
    }
    public String getModelId() {        return modelId;    }    public void setModelId(String modelId) {        this.modelId = modelId;    }    public String getExcludeModelId() {        return excludeModelId;    }    public void setExcludeModelId(String excludeModelId) {        this.excludeModelId = excludeModelId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ModelExclusionId that)) {
            return false;
        }
        return Objects.equals(modelId, that.modelId) && Objects.equals(excludeModelId, that.excludeModelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelId, excludeModelId);
    }
}
