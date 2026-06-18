package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SystemParamId implements Serializable {

    @Column(name = "ORG_ID")
    private String orgId;

    @Column(name = "TASK_TYPE_ID")
    private String taskTypeId;

    @Column(name = "PARAM_NAME")
    private String paramName;

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }
    public String getTaskTypeId() { return taskTypeId; }
    public void setTaskTypeId(String taskTypeId) { this.taskTypeId = taskTypeId; }
    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SystemParamId)) {
            return false;
        }
        SystemParamId that = (SystemParamId) o;
        return Objects.equals(orgId, that.orgId)
                && Objects.equals(taskTypeId, that.taskTypeId)
                && Objects.equals(paramName, that.paramName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orgId, taskTypeId, paramName);
    }
}
