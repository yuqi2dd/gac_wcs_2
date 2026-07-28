package com.worldline.wcs.base.jpa.legacycss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

/**
 * 催收员与坐席映射实体，对应表 SM_USER_AGENT。
 */
@Entity
@Table(name = "SM_USER_AGENT")
public class UserAgent {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "userAgentSeq")
    @SequenceGenerator(name = "userAgentSeq", sequenceName = "SEQUENCE_USER_AGENT", allocationSize = 1)
    @Column(name = "SEQ")
    private Integer seq;

    @Column(name = "USER_ID", nullable = false, length = 255)
    private String userId;

    @Column(name = "AGENT_ID", nullable = false, length = 35)
    private String agentId;

    @Column(name = "PHONE_NUM", nullable = false, length = 15)
    private String phoneNum;

    @Column(name = "UPDATE_USER_ID", nullable = false, length = 255)
    private String modifyUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DT", nullable = false)
    private Date modifyDatetime;

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public Date getModifyDatetime() {
        return modifyDatetime;
    }

    public void setModifyDatetime(Date modifyDatetime) {
        this.modifyDatetime = modifyDatetime;
    }
}
