package com.worldline.wcs.base.jpa.categoryposition;

import java.io.Serializable;
import java.util.Objects;

public class CategoryPositionId implements Serializable {

    private String taskCategoryId;
    private String positionId;

    public CategoryPositionId() {
    }
    public String getTaskCategoryId() {        return taskCategoryId;    }    public void setTaskCategoryId(String taskCategoryId) {        this.taskCategoryId = taskCategoryId;    }    public String getPositionId() {        return positionId;    }    public void setPositionId(String positionId) {        this.positionId = positionId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CategoryPositionId that)) {
            return false;
        }
        return Objects.equals(taskCategoryId, that.taskCategoryId) && Objects.equals(positionId, that.positionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskCategoryId, positionId);
    }
}
