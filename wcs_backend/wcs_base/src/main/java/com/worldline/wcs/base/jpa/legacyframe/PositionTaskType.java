package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@IdClass(PositionTaskTypeId.class)
@Table(name = "SM_POSITION_TASK_TYPE")
public class PositionTaskType {

    @Id
    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Id
    @Column(name = "TASK_TYPE_ID", length = 10)
    private String taskTypeId;

    @Column(name = "POWER")
    private Integer power;

    @Column(name = "LM_COMMISSION_RATE")
    private BigDecimal lmCommissionRate;

    @Column(name = "TASK_TYPE_ID", nullable = false, length = 10)
    private String taskType;

    @Column(name = "POSITION_ID", nullable = false, length = 10)
    private String position;

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }

    public BigDecimal getLmCommissionRate() {
        return lmCommissionRate;
    }

    public void setLmCommissionRate(BigDecimal lmCommissionRate) {
        this.lmCommissionRate = lmCommissionRate;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }
}
