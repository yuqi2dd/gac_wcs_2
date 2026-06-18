package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ModelTypeCreateRequest {
    @NotBlank
    @Size(max = 8)
    private String modelTypeId;

    @NotBlank
    @Size(max = 60)
    private String modeltypeName;

    @Size(max = 60)
    private String modeltypeNameEn;

    @NotBlank
    @Size(max = 1)
    private String isvalid;

    @Size(max = 100)
    private String icon;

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
