package com.worldline.wcs.base.jpa.system.entity;

import java.io.Serializable;
import java.util.Objects;

public class UserPositionId implements Serializable {

    private String userId;
    private String positionId;

    public UserPositionId() {
    }

    public UserPositionId(String userId, String positionId) {
        this.userId = userId;
        this.positionId = positionId;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserPositionId that)) {
            return false;
        }
        return Objects.equals(userId, that.userId) && Objects.equals(positionId, that.positionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, positionId);
    }
}
