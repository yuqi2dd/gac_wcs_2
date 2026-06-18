package com.worldline.wcs.base.jpa.appinfo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "APP_Route")
public class AppRoute {

    @Id
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "type")
    private String type;

    @Column(name = "curr_State")
    private String currState;

    @Column(name = "TASK_LINE_ID")
    private String taskLineId;

    @Column(name = "START_SIGN_ID")
    private String startSignId;

    @Column(name = "END_SIGN_ID")
    private String endSignId;

    @Column(name = "DISTANCE")
    private Double distance;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DATE")
    private Date updateDate;

    @Column(name = "user_Id")
    private String userId;

    @Column(name = "FLAG")
    private String flag;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCurrState() {
        return currState;
    }

    public void setCurrState(String currState) {
        this.currState = currState;
    }

    public String getTaskLineId() {
        return taskLineId;
    }

    public void setTaskLineId(String taskLineId) {
        this.taskLineId = taskLineId;
    }

    public String getStartSignId() {
        return startSignId;
    }

    public void setStartSignId(String startSignId) {
        this.startSignId = startSignId;
    }

    public String getEndSignId() {
        return endSignId;
    }

    public void setEndSignId(String endSignId) {
        this.endSignId = endSignId;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }
}
