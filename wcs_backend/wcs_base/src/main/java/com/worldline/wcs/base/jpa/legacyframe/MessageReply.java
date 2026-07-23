package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_MESSAGE_REPLY")
public class MessageReply {

    @Id
    @Column(name = "MR_ID")
    private Integer mrId;

    @Column(name = "REPLY_BODY", length = 300)
    private String replyBody;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REPLY_TIME")
    private Date replyTime;

    @Column(name = "MESSAGE_ID", nullable = false)
    private Integer message;

    @Column(name = "REPLIER_ID", nullable = false)
    private String replier;

    /** 发件人是否已读该回复，对应列 mread。 */
    @Column(name = "mread", length = 1)
    private String msgRead;

    public Integer getMrId() {
        return mrId;
    }

    public void setMrId(Integer mrId) {
        this.mrId = mrId;
    }

    public String getReplyBody() {
        return replyBody;
    }

    public void setReplyBody(String replyBody) {
        this.replyBody = replyBody;
    }

    public Date getReplyTime() {
        return replyTime;
    }

    public void setReplyTime(Date replyTime) {
        this.replyTime = replyTime;
    }

    public Integer getMessage() {
        return message;
    }

    public void setMessage(Integer message) {
        this.message = message;
    }

    public String getReplier() {
        return replier;
    }

    public void setReplier(String replier) {
        this.replier = replier;
    }

    public String getMsgRead() {
        return msgRead;
    }

    public void setMsgRead(String msgRead) {
        this.msgRead = msgRead;
    }
}
