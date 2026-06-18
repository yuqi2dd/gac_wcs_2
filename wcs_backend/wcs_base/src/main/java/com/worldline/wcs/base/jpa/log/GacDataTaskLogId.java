package com.worldline.wcs.base.jpa.log;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class GacDataTaskLogId implements Serializable {

    private String taskName;
    private Date taskDate;

    public GacDataTaskLogId() {
    }
    public String getTaskName() {        return taskName;    }    public void setTaskName(String taskName) {        this.taskName = taskName;    }    public Date getTaskDate() {        return taskDate;    }    public void setTaskDate(Date taskDate) {        this.taskDate = taskDate;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacDataTaskLogId that)) {
            return false;
        }
        return Objects.equals(taskName, that.taskName) && Objects.equals(taskDate, that.taskDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskName, taskDate);
    }
}
