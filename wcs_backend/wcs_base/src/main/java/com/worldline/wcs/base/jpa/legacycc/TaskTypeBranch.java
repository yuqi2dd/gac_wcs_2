package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PM_TASK_TYPE_BRANCH")
public class TaskTypeBranch {

    @Id
    @Column(name = "TASK_TYPE_ID", length = 10)
    private String taskTypeId;

    @Column(name = "BRANCH", nullable = false, length = 4)
    private String branch;

    @Column(name = "HAND_COUNT", nullable = false)
    private Integer handCount;

    @Column(name = "IS_CZL", nullable = false, length = 1)
    private String isCZL;

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Integer getHandCount() {
        return handCount;
    }

    public void setHandCount(Integer handCount) {
        this.handCount = handCount;
    }

    public String getIsCZL() {
        return isCZL;
    }

    public void setIsCZL(String isCZL) {
        this.isCZL = isCZL;
    }
}
