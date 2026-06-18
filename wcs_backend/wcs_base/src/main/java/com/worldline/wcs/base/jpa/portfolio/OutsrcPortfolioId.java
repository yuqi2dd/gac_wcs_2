package com.worldline.wcs.base.jpa.portfolio;

import java.io.Serializable;
import java.util.Objects;

public class OutsrcPortfolioId implements Serializable {

    private String taskId;
    private Integer stage;

    public OutsrcPortfolioId() {
    }
    public String getTaskId() {        return taskId;    }    public void setTaskId(String taskId) {        this.taskId = taskId;    }    public Integer getStage() {        return stage;    }    public void setStage(Integer stage) {        this.stage = stage;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OutsrcPortfolioId that)) {
            return false;
        }
        return Objects.equals(taskId, that.taskId) && Objects.equals(stage, that.stage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId, stage);
    }
}
