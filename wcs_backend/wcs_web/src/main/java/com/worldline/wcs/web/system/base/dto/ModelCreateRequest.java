package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ModelCreateRequest {
    @NotBlank
    @Size(max = 10)
    private String modelId;

    @NotBlank
    @Size(max = 8)
    private String modelTypeId;

    @NotBlank
    @Size(max = 40)
    private String modelName;

    @Size(max = 40)
    private String modelNameEng;

    @Size(max = 120)
    private String modelUrl;

    @Size(max = 60)
    private String modelKey;

    @Size(max = 64)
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
