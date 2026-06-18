package com.worldline.wcs.web.system.base.dto;

import java.util.List;

public class RoleModelsUpdateRequest {
    private List<String> modelIds;

    public List<String> getModelIds() { return modelIds; }
    public void setModelIds(List<String> modelIds) { this.modelIds = modelIds; }
}
