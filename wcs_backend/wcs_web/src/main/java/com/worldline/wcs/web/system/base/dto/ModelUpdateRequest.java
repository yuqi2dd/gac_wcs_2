package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.Size;

public class ModelUpdateRequest {
    @Size(max = 8)
    private String modelTypeId;

    @Size(max = 40)
    private String modelName;

    @Size(max = 40)
    private String modelNameEng;

    @Size(max = 120)
    private String modelUrl;

    @Size(max = 64)
    private String icon;

    public String getModelTypeId() { return modelTypeId; }
    public void setModelTypeId(String modelTypeId) { this.modelTypeId = modelTypeId; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getModelNameEng() { return modelNameEng; }
    public void setModelNameEng(String modelNameEng) { this.modelNameEng = modelNameEng; }
    public String getModelUrl() { return modelUrl; }
    public void setModelUrl(String modelUrl) { this.modelUrl = modelUrl; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
