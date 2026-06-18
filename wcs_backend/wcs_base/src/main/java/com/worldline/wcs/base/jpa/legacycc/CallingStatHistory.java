package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "RP_CALLING_STAT_HISTORY")
public class CallingStatHistory {

    @Id
    @Column(name = "ID")
    private Long id;

    @Temporal(TemporalType.DATE)
    @Column(name = "RECORD_DATE")
    private Date recordDate;

    @Column(name = "USER_ID", length = 255)
    private String userId;

    @Column(name = "AGENT_ID", length = 15)
    private String agentId;

    @Column(name = "OUTBOUND_COUNT")
    private Integer outBoundCount;

    @Column(name = "OUTBOUND_SUCC_COUNT")
    private Integer outBoundSuccCount;

    @Column(name = "INBOUND_COUNT")
    private Integer inBoundCount;

    @Column(name = "INBOUND_SUCC_COUNT")
    private Integer inBoundSuccCount;

    @Column(name = "TOTAL_CALLING_COUNT")
    private Integer totalCallingCount;

    @Column(name = "TOTAL_CALLING_SUCC_COUNT")
    private Integer totalCallingSuccCount;

    @Column(name = "INBOUND_DURATION")
    private Integer inBoundDuration;

    @Column(name = "OUTBOUND_DURATION")
    private Integer outBoundDuration;

    @Column(name = "TOTAL_CALLING_DURATION")
    private Integer totalCallingDuration;

    @Column(name = "DIALING_DURATION")
    private Integer dialingDuration;

    @Column(name = "READY_DURATION")
    private Integer readyDuration;

    @Column(name = "BREAK_DURATION")
    private Integer breakDuration;

    @Column(name = "HOLD_DURATION")
    private Integer holdDuration;

    @Column(name = "MEETING_DURATION")
    private Integer meetingDuration;

    @Column(name = "TRAINING_DURATION")
    private Integer trainingDuration;

    @Column(name = "AFTER_TREATMENT_DURATION")
    private Integer afterTreatmentDuration;

    @Column(name = "OTHER_DURATION")
    private Integer otherDuration;

    @Column(name = "INBOUND_DURATION_SEC")
    private Integer inBoundDurationSec;

    @Column(name = "OUTBOUND_DURATION_SEC")
    private Integer outBoundDurationSec;

    @Column(name = "TOTAL_CALL_DURATION_SEC")
    private Integer totalCallDurationSec;

    @Column(name = "DIALING_DURATION_SEC")
    private Integer dialingDurationSec;

    @Column(name = "READY_DURATION_SEC")
    private Integer readyDurationSec;

    @Column(name = "BREAK_DURATION_SEC")
    private Integer breakDurationSec;

    @Column(name = "HOLD_DURATION_SEC")
    private Integer holdDurationSec;

    @Column(name = "MEETING_DURATION_SEC")
    private Integer meetingDurationSec;

    @Column(name = "TRAINING_DURATION_SEC")
    private Integer trainingDurationSec;

    @Column(name = "AFTER_DURATION_SEC")
    private Integer afterDurationSec;

    @Column(name = "OTHER_DURATION_SEC")
    private Integer otherDurationSec;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(Date recordDate) {
        this.recordDate = recordDate;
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

    public Integer getOutBoundCount() {
        return outBoundCount;
    }

    public void setOutBoundCount(Integer outBoundCount) {
        this.outBoundCount = outBoundCount;
    }

    public Integer getOutBoundSuccCount() {
        return outBoundSuccCount;
    }

    public void setOutBoundSuccCount(Integer outBoundSuccCount) {
        this.outBoundSuccCount = outBoundSuccCount;
    }

    public Integer getInBoundCount() {
        return inBoundCount;
    }

    public void setInBoundCount(Integer inBoundCount) {
        this.inBoundCount = inBoundCount;
    }

    public Integer getInBoundSuccCount() {
        return inBoundSuccCount;
    }

    public void setInBoundSuccCount(Integer inBoundSuccCount) {
        this.inBoundSuccCount = inBoundSuccCount;
    }

    public Integer getTotalCallingCount() {
        return totalCallingCount;
    }

    public void setTotalCallingCount(Integer totalCallingCount) {
        this.totalCallingCount = totalCallingCount;
    }

    public Integer getTotalCallingSuccCount() {
        return totalCallingSuccCount;
    }

    public void setTotalCallingSuccCount(Integer totalCallingSuccCount) {
        this.totalCallingSuccCount = totalCallingSuccCount;
    }

    public Integer getInBoundDuration() {
        return inBoundDuration;
    }

    public void setInBoundDuration(Integer inBoundDuration) {
        this.inBoundDuration = inBoundDuration;
    }

    public Integer getOutBoundDuration() {
        return outBoundDuration;
    }

    public void setOutBoundDuration(Integer outBoundDuration) {
        this.outBoundDuration = outBoundDuration;
    }

    public Integer getTotalCallingDuration() {
        return totalCallingDuration;
    }

    public void setTotalCallingDuration(Integer totalCallingDuration) {
        this.totalCallingDuration = totalCallingDuration;
    }

    public Integer getDialingDuration() {
        return dialingDuration;
    }

    public void setDialingDuration(Integer dialingDuration) {
        this.dialingDuration = dialingDuration;
    }

    public Integer getReadyDuration() {
        return readyDuration;
    }

    public void setReadyDuration(Integer readyDuration) {
        this.readyDuration = readyDuration;
    }

    public Integer getBreakDuration() {
        return breakDuration;
    }

    public void setBreakDuration(Integer breakDuration) {
        this.breakDuration = breakDuration;
    }

    public Integer getHoldDuration() {
        return holdDuration;
    }

    public void setHoldDuration(Integer holdDuration) {
        this.holdDuration = holdDuration;
    }

    public Integer getMeetingDuration() {
        return meetingDuration;
    }

    public void setMeetingDuration(Integer meetingDuration) {
        this.meetingDuration = meetingDuration;
    }

    public Integer getTrainingDuration() {
        return trainingDuration;
    }

    public void setTrainingDuration(Integer trainingDuration) {
        this.trainingDuration = trainingDuration;
    }

    public Integer getAfterTreatmentDuration() {
        return afterTreatmentDuration;
    }

    public void setAfterTreatmentDuration(Integer afterTreatmentDuration) {
        this.afterTreatmentDuration = afterTreatmentDuration;
    }

    public Integer getOtherDuration() {
        return otherDuration;
    }

    public void setOtherDuration(Integer otherDuration) {
        this.otherDuration = otherDuration;
    }

    public Integer getInBoundDurationSec() {
        return inBoundDurationSec;
    }

    public void setInBoundDurationSec(Integer inBoundDurationSec) {
        this.inBoundDurationSec = inBoundDurationSec;
    }

    public Integer getOutBoundDurationSec() {
        return outBoundDurationSec;
    }

    public void setOutBoundDurationSec(Integer outBoundDurationSec) {
        this.outBoundDurationSec = outBoundDurationSec;
    }

    public Integer getTotalCallDurationSec() {
        return totalCallDurationSec;
    }

    public void setTotalCallDurationSec(Integer totalCallDurationSec) {
        this.totalCallDurationSec = totalCallDurationSec;
    }

    public Integer getDialingDurationSec() {
        return dialingDurationSec;
    }

    public void setDialingDurationSec(Integer dialingDurationSec) {
        this.dialingDurationSec = dialingDurationSec;
    }

    public Integer getReadyDurationSec() {
        return readyDurationSec;
    }

    public void setReadyDurationSec(Integer readyDurationSec) {
        this.readyDurationSec = readyDurationSec;
    }

    public Integer getBreakDurationSec() {
        return breakDurationSec;
    }

    public void setBreakDurationSec(Integer breakDurationSec) {
        this.breakDurationSec = breakDurationSec;
    }

    public Integer getHoldDurationSec() {
        return holdDurationSec;
    }

    public void setHoldDurationSec(Integer holdDurationSec) {
        this.holdDurationSec = holdDurationSec;
    }

    public Integer getMeetingDurationSec() {
        return meetingDurationSec;
    }

    public void setMeetingDurationSec(Integer meetingDurationSec) {
        this.meetingDurationSec = meetingDurationSec;
    }

    public Integer getTrainingDurationSec() {
        return trainingDurationSec;
    }

    public void setTrainingDurationSec(Integer trainingDurationSec) {
        this.trainingDurationSec = trainingDurationSec;
    }

    public Integer getAfterDurationSec() {
        return afterDurationSec;
    }

    public void setAfterDurationSec(Integer afterDurationSec) {
        this.afterDurationSec = afterDurationSec;
    }

    public Integer getOtherDurationSec() {
        return otherDurationSec;
    }

    public void setOtherDurationSec(Integer otherDurationSec) {
        this.otherDurationSec = otherDurationSec;
    }
}
