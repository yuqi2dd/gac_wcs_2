package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(UserPositionId.class)
@Table(name = "SM_USER_POSITION")
public class UserPosition {

    @Id
    @Column(name = "USER_ID")
    private String userId;

    @Id
    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "POWER")
    private Integer power;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }
    public Integer getPower() { return power; }
    public void setPower(Integer power) { this.power = power; }
}
