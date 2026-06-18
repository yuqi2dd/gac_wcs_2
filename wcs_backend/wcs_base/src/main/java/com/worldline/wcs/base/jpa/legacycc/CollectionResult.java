package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_COLLECTION_RESULT")
public class CollectionResult {

    @Id
    @Column(name = "RESULT_SEQUENCE")
    private Integer resultSeq;

    @Temporal(TemporalType.DATE)
    @Column(name = "BIZ_DATE", nullable = false)
    private Date bizDate;

    @Column(name = "TASK_ID", nullable = false, length = 20)
    private String taskId;

    @Column(name = "TASK_TYPE_ID", nullable = false, length = 10)
    private String taskTypeId;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "PHONE1", length = 20)
    private String phone1;

    @Column(name = "PHONE2", length = 20)
    private String phone2;

    @Column(name = "PHONE3", length = 20)
    private String phone3;

    @Column(name = "PHONE4", length = 20)
    private String phone4;

    @Column(name = "PHONE5", length = 20)
    private String phone5;

    @Column(name = "PHONE6", length = 20)
    private String phone6;

    @Column(name = "AGENT_ID", length = 10)
    private String agentId;

    @Temporal(TemporalType.DATE)
    @Column(name = "DTE")
    private Date date;

    @Column(name = "TME", length = 8)
    private String time;

    @Column(name = "CODE", length = 3)
    private String code;

    @Column(name = "TME_STAMP")
    private Integer timestamp;

    @Column(name = "DAILER_ID", length = 3)
    private String dialerId;

    @Temporal(TemporalType.DATE)
    @Column(name = "ABDN_DTE")
    private Date abdndte;

    @Column(name = "ABDN_TME", length = 8)
    private String abdntme;

    @Column(name = "ABDN_CODE", length = 3)
    private String abdncode;

    @Column(name = "JOB_NAME", length = 20)
    private String jobName;

    @Column(name = "COUNTER")
    private Integer counter;

    @Temporal(TemporalType.DATE)
    @Column(name = "ENTRY_DATE")
    private Date entryDate;

    @Column(name = "STATUS_FLAG", length = 1)
    private String statusFlag;

    @Column(name = "RECALL_NAME", length = 30)
    private String recallName;

    @Temporal(TemporalType.DATE)
    @Column(name = "RECALL_DATE")
    private Date recallDate;

    @Column(name = "RECALL_TIME", length = 8)
    private String recallTime;

    @Column(name = "RECALL_PHONE", length = 2)
    private String recallPhone;

    @Column(name = "RECALL_NUMBER", length = 20)
    private String recallNumber;

    @Column(name = "DAYS_CNT")
    private Integer dayscnt;

    @Column(name = "JOB_ID", length = 8)
    private String jobId;

    @Column(name = "SHADOW_JOB", length = 20)
    private String shadowJob;

    @Column(name = "MASTER_ZONE", length = 1)
    private String masterZone;

    @Column(name = "RECALL_NUMBER2", length = 12)
    private String recallNumber2;

    @Column(name = "DUPE_REC", length = 10)
    private String duperec;

    @Temporal(TemporalType.DATE)
    @Column(name = "lAST_DATE1")
    private Date lastDate1;

    @Column(name = "LAST_TIME1", length = 8)
    private String lastTime1;

    @Column(name = "LAST_STAT1", length = 3)
    private String lastStat1;

    @Temporal(TemporalType.DATE)
    @Column(name = "lAST_DATE2")
    private Date lastDate2;

    @Column(name = "LAST_TIME2", length = 8)
    private String lastTime2;

    @Column(name = "LAST_STAT2", length = 3)
    private String lastStat2;

    @Temporal(TemporalType.DATE)
    @Column(name = "lAST_DATE3")
    private Date lastDate3;

    @Column(name = "LAST_TIME3", length = 8)
    private String lastTime3;

    @Column(name = "LAST_STAT3", length = 3)
    private String lastStat3;

    @Temporal(TemporalType.DATE)
    @Column(name = "lAST_DATE4")
    private Date lastDate4;

    @Column(name = "LAST_TIME4", length = 8)
    private String lastTime4;

    @Column(name = "LAST_STAT4", length = 3)
    private String lastStat4;

    @Temporal(TemporalType.DATE)
    @Column(name = "lAST_DATE5")
    private Date lastDate5;

    @Column(name = "LAST_TIME5", length = 8)
    private String lastTime5;

    @Column(name = "LAST_STAT5", length = 3)
    private String lastStat5;

    @Temporal(TemporalType.DATE)
    @Column(name = "lAST_DATE6")
    private Date lastDate6;

    @Column(name = "LAST_TIME6", length = 8)
    private String lastTime6;

    @Column(name = "LAST_STAT6", length = 3)
    private String lastStat6;

    public Integer getResultSeq() {
        return resultSeq;
    }

    public void setResultSeq(Integer resultSeq) {
        this.resultSeq = resultSeq;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getPhone1() {
        return phone1;
    }

    public void setPhone1(String phone1) {
        this.phone1 = phone1;
    }

    public String getPhone2() {
        return phone2;
    }

    public void setPhone2(String phone2) {
        this.phone2 = phone2;
    }

    public String getPhone3() {
        return phone3;
    }

    public void setPhone3(String phone3) {
        this.phone3 = phone3;
    }

    public String getPhone4() {
        return phone4;
    }

    public void setPhone4(String phone4) {
        this.phone4 = phone4;
    }

    public String getPhone5() {
        return phone5;
    }

    public void setPhone5(String phone5) {
        this.phone5 = phone5;
    }

    public String getPhone6() {
        return phone6;
    }

    public void setPhone6(String phone6) {
        this.phone6 = phone6;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Integer timestamp) {
        this.timestamp = timestamp;
    }

    public String getDialerId() {
        return dialerId;
    }

    public void setDialerId(String dialerId) {
        this.dialerId = dialerId;
    }

    public Date getAbdndte() {
        return abdndte;
    }

    public void setAbdndte(Date abdndte) {
        this.abdndte = abdndte;
    }

    public String getAbdntme() {
        return abdntme;
    }

    public void setAbdntme(String abdntme) {
        this.abdntme = abdntme;
    }

    public String getAbdncode() {
        return abdncode;
    }

    public void setAbdncode(String abdncode) {
        this.abdncode = abdncode;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public Integer getCounter() {
        return counter;
    }

    public void setCounter(Integer counter) {
        this.counter = counter;
    }

    public Date getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }

    public String getStatusFlag() {
        return statusFlag;
    }

    public void setStatusFlag(String statusFlag) {
        this.statusFlag = statusFlag;
    }

    public String getRecallName() {
        return recallName;
    }

    public void setRecallName(String recallName) {
        this.recallName = recallName;
    }

    public Date getRecallDate() {
        return recallDate;
    }

    public void setRecallDate(Date recallDate) {
        this.recallDate = recallDate;
    }

    public String getRecallTime() {
        return recallTime;
    }

    public void setRecallTime(String recallTime) {
        this.recallTime = recallTime;
    }

    public String getRecallPhone() {
        return recallPhone;
    }

    public void setRecallPhone(String recallPhone) {
        this.recallPhone = recallPhone;
    }

    public String getRecallNumber() {
        return recallNumber;
    }

    public void setRecallNumber(String recallNumber) {
        this.recallNumber = recallNumber;
    }

    public Integer getDayscnt() {
        return dayscnt;
    }

    public void setDayscnt(Integer dayscnt) {
        this.dayscnt = dayscnt;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getShadowJob() {
        return shadowJob;
    }

    public void setShadowJob(String shadowJob) {
        this.shadowJob = shadowJob;
    }

    public String getMasterZone() {
        return masterZone;
    }

    public void setMasterZone(String masterZone) {
        this.masterZone = masterZone;
    }

    public String getRecallNumber2() {
        return recallNumber2;
    }

    public void setRecallNumber2(String recallNumber2) {
        this.recallNumber2 = recallNumber2;
    }

    public String getDuperec() {
        return duperec;
    }

    public void setDuperec(String duperec) {
        this.duperec = duperec;
    }

    public Date getLastDate1() {
        return lastDate1;
    }

    public void setLastDate1(Date lastDate1) {
        this.lastDate1 = lastDate1;
    }

    public String getLastTime1() {
        return lastTime1;
    }

    public void setLastTime1(String lastTime1) {
        this.lastTime1 = lastTime1;
    }

    public String getLastStat1() {
        return lastStat1;
    }

    public void setLastStat1(String lastStat1) {
        this.lastStat1 = lastStat1;
    }

    public Date getLastDate2() {
        return lastDate2;
    }

    public void setLastDate2(Date lastDate2) {
        this.lastDate2 = lastDate2;
    }

    public String getLastTime2() {
        return lastTime2;
    }

    public void setLastTime2(String lastTime2) {
        this.lastTime2 = lastTime2;
    }

    public String getLastStat2() {
        return lastStat2;
    }

    public void setLastStat2(String lastStat2) {
        this.lastStat2 = lastStat2;
    }

    public Date getLastDate3() {
        return lastDate3;
    }

    public void setLastDate3(Date lastDate3) {
        this.lastDate3 = lastDate3;
    }

    public String getLastTime3() {
        return lastTime3;
    }

    public void setLastTime3(String lastTime3) {
        this.lastTime3 = lastTime3;
    }

    public String getLastStat3() {
        return lastStat3;
    }

    public void setLastStat3(String lastStat3) {
        this.lastStat3 = lastStat3;
    }

    public Date getLastDate4() {
        return lastDate4;
    }

    public void setLastDate4(Date lastDate4) {
        this.lastDate4 = lastDate4;
    }

    public String getLastTime4() {
        return lastTime4;
    }

    public void setLastTime4(String lastTime4) {
        this.lastTime4 = lastTime4;
    }

    public String getLastStat4() {
        return lastStat4;
    }

    public void setLastStat4(String lastStat4) {
        this.lastStat4 = lastStat4;
    }

    public Date getLastDate5() {
        return lastDate5;
    }

    public void setLastDate5(Date lastDate5) {
        this.lastDate5 = lastDate5;
    }

    public String getLastTime5() {
        return lastTime5;
    }

    public void setLastTime5(String lastTime5) {
        this.lastTime5 = lastTime5;
    }

    public String getLastStat5() {
        return lastStat5;
    }

    public void setLastStat5(String lastStat5) {
        this.lastStat5 = lastStat5;
    }

    public Date getLastDate6() {
        return lastDate6;
    }

    public void setLastDate6(Date lastDate6) {
        this.lastDate6 = lastDate6;
    }

    public String getLastTime6() {
        return lastTime6;
    }

    public void setLastTime6(String lastTime6) {
        this.lastTime6 = lastTime6;
    }

    public String getLastStat6() {
        return lastStat6;
    }

    public void setLastStat6(String lastStat6) {
        this.lastStat6 = lastStat6;
    }
}
