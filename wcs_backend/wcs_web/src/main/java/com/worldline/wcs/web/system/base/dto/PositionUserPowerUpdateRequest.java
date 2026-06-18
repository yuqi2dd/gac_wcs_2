package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PositionUserPowerUpdateRequest {
    @NotNull
    @Min(0)
    private Integer power;

    public Integer getPower() { return power; }
    public void setPower(Integer power) { this.power = power; }
}
