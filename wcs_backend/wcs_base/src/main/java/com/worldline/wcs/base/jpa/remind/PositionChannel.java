package com.worldline.wcs.base.jpa.remind;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_POSITION_CHANNEL")
public class PositionChannel {

    @Id
    @Column(name = "QUE_SEQ", length = 20)
    private String queSeq;

    @Column(name = "TASK_TYPE_ID", length = 20)
    private String taskTypeName;

    @Column(name = "POSITION_ID", length = 20)
    private String positionId;

    @Column(name = "CHANNEL", length = 2)
    private String channel;

    @Column(name = "REMIND_TYPE", length = 2)
    private String remindType;

    @Column(name = "ISVALID", length = 2)
    private String isvalid;

    public String getQueSeq() {
        return queSeq;
    }

    public void setQueSeq(String queSeq) {
        this.queSeq = queSeq;
    }

    public String getTaskTypeName() {
        return taskTypeName;
    }

    public void setTaskTypeName(String taskTypeName) {
        this.taskTypeName = taskTypeName;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getRemindType() {
        return remindType;
    }

    public void setRemindType(String remindType) {
        this.remindType = remindType;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
