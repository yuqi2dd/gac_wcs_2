package com.worldline.wcs.web.bizparameters.csuserarea;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CsUserAreaId implements Serializable {

    @Column(name = "USER_ID", nullable = false)
    private String userId;

    @Column(name = "AREA_CODE", nullable = false, length = 4)
    private String areaCode;

    @Column(name = "TASK_CATEGORY", nullable = false, length = 32)
    private String taskCategory;

    @Column(name = "POSITION_ID", nullable = false, length = 32)
    private String positionId;

    @Column(name = "TYPE", nullable = false, length = 1)
    private String type;

    @Column(name = "OD_DAYS_START", nullable = false)
    private Integer odDaysStart;

    @Column(name = "OD_DAYS_END", nullable = false)
    private Integer odDaysEnd;

    @Column(name = "OUTSOURCE_LITIGA_FLAG", nullable = false, length = 1)
    private String outsourceLitigaFlag;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    public String getTaskCategory() {
        return taskCategory;
    }

    public void setTaskCategory(String taskCategory) {
        this.taskCategory = taskCategory;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getOdDaysStart() {
        return odDaysStart;
    }

    public void setOdDaysStart(Integer odDaysStart) {
        this.odDaysStart = odDaysStart;
    }

    public Integer getOdDaysEnd() {
        return odDaysEnd;
    }

    public void setOdDaysEnd(Integer odDaysEnd) {
        this.odDaysEnd = odDaysEnd;
    }

    public String getOutsourceLitigaFlag() {
        return outsourceLitigaFlag;
    }

    public void setOutsourceLitigaFlag(String outsourceLitigaFlag) {
        this.outsourceLitigaFlag = outsourceLitigaFlag;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CsUserAreaId that)) {
            return false;
        }
        return Objects.equals(userId, that.userId)
                && Objects.equals(areaCode, that.areaCode)
                && Objects.equals(taskCategory, that.taskCategory)
                && Objects.equals(positionId, that.positionId)
                && Objects.equals(type, that.type)
                && Objects.equals(odDaysStart, that.odDaysStart)
                && Objects.equals(odDaysEnd, that.odDaysEnd)
                && Objects.equals(outsourceLitigaFlag, that.outsourceLitigaFlag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, areaCode, taskCategory, positionId, type, odDaysStart, odDaysEnd, outsourceLitigaFlag);
    }
}
