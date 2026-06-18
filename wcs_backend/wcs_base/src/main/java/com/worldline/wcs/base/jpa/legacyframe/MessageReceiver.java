package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_MESSAGE_RECEIVER")
public class MessageReceiver {

    @Id
    @Column(name = "MR_ID")
    private Integer mrId;

    @Column(name = "MREAD")
    private String msgRead;

    @Column(name = "IS_SENDER")
    private String isSender;

    @Column(name = "RECEIVER_ID", nullable = false)
    private String receiver;

    @Column(name = "MESSAGE_ID", nullable = false)
    private Integer msg;

    public Integer getMrId() {
        return mrId;
    }

    public void setMrId(Integer mrId) {
        this.mrId = mrId;
    }

    public String getMsgRead() {
        return msgRead;
    }

    public void setMsgRead(String msgRead) {
        this.msgRead = msgRead;
    }

    public String getIsSender() {
        return isSender;
    }

    public void setIsSender(String isSender) {
        this.isSender = isSender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public Integer getMsg() {
        return msg;
    }

    public void setMsg(Integer msg) {
        this.msg = msg;
    }
}
