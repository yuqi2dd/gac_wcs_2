package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class PositionUserAssignmentDto {
    @NotBlank
    private String userId;

    @Min(0)
    private Integer power;

    @Min(0)
    private Integer capacity;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Integer getPower() { return power; }
    public void setPower(Integer power) { this.power = power; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
