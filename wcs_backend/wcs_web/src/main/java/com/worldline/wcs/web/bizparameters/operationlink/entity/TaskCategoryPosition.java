package com.worldline.wcs.web.bizparameters.operationlink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/**
 * 任务队列与岗位关系
 */
@Entity
@IdClass(TaskCategoryPositionId.class)
@Table(name = "TH_TASK_CATEGORY_POSITION")
public class TaskCategoryPosition {

    @Id
    @Column(name = "TASK_CATEGORY_ID")
    private String taskCategoryId;

    @Id
    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "POWER")
    private Integer power;

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }
}
