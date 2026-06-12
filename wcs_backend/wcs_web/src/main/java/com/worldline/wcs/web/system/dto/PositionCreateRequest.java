package com.worldline.wcs.web.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PositionCreateRequest {
    @NotBlank
    @Size(max = 10)
    private String positionId;

    @NotBlank
    @Size(max = 10)
    private String parentPositionId;

    @NotBlank
    @Size(max = 60)
    private String positionName;

    @Size(max = 60)
    @Pattern(regexp = "^[^\\u4E00-\\u9FFF]*$", message = "positionNameEn must not contain Chinese characters")
    private String positionNameEn;

    @Size(max = 90)
    private String positionDesc;

    @Pattern(regexp = "^[YN]?$", message = "isOutsource must be Y or N")
    private String isOutsource;

    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }
    public String getParentPositionId() { return parentPositionId; }
    public void setParentPositionId(String parentPositionId) { this.parentPositionId = parentPositionId; }
    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public String getPositionNameEn() { return positionNameEn; }
    public void setPositionNameEn(String positionNameEn) { this.positionNameEn = positionNameEn; }
    public String getPositionDesc() { return positionDesc; }
    public void setPositionDesc(String positionDesc) { this.positionDesc = positionDesc; }
    public String getIsOutsource() { return isOutsource; }
    public void setIsOutsource(String isOutsource) { this.isOutsource = isOutsource; }
}
