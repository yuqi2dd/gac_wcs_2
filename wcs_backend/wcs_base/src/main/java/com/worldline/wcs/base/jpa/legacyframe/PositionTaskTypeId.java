package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Objects;

public class PositionTaskTypeId implements Serializable {

    private String positionId;
    private String taskTypeId;

    public PositionTaskTypeId() {
    }
    public String getPositionId() {        return positionId;    }    public void setPositionId(String positionId) {        this.positionId = positionId;    }    public String getTaskTypeId() {        return taskTypeId;    }    public void setTaskTypeId(String taskTypeId) {        this.taskTypeId = taskTypeId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PositionTaskTypeId that)) {
            return false;
        }
        return Objects.equals(positionId, that.positionId) && Objects.equals(taskTypeId, that.taskTypeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(positionId, taskTypeId);
    }
}
