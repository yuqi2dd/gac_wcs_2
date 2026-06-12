package net.atos.wcs.entity.task;
// default package

import java.util.Date;


/**
 * RuTrace entity. @author MyEclipse Persistence Tools
 */

public class RuTrace  implements java.io.Serializable {


    // Fields    

     private String traceId;
     private String caseId;
     private String taskIdFrom;
     private String taskIdTarget;
     private String taskCategoryIdFrom;
     private String taskCategoryNameFrom;
     private String taskCategoryIdTarget;
     private String taskCategoryNameTarget;
     private String operatorId;
     private String targetOperator;
     private Date operateTime;


    // Constructors

    /** default constructor */
    public RuTrace() {
    }

    // Property accessors

    public String getTraceId() {
        return this.traceId;
    }
    
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getCaseId() {
        return this.caseId;
    }
    
    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getTaskIdFrom() {
        return this.taskIdFrom;
    }
    
    public void setTaskIdFrom(String taskIdFrom) {
        this.taskIdFrom = taskIdFrom;
    }

    public String getTaskIdTarget() {
        return this.taskIdTarget;
    }
    
    public void setTaskIdTarget(String taskIdTarget) {
        this.taskIdTarget = taskIdTarget;
    }

    public String getTaskCategoryIdFrom() {
        return this.taskCategoryIdFrom;
    }
    
    public void setTaskCategoryIdFrom(String taskCategoryIdFrom) {
        this.taskCategoryIdFrom = taskCategoryIdFrom;
    }

    public String getTaskCategoryNameFrom() {
        return this.taskCategoryNameFrom;
    }
    
    public void setTaskCategoryNameFrom(String taskCategoryNameFrom) {
        this.taskCategoryNameFrom = taskCategoryNameFrom;
    }

    public String getTaskCategoryIdTarget() {
        return this.taskCategoryIdTarget;
    }
    
    public void setTaskCategoryIdTarget(String taskCategoryIdTarget) {
        this.taskCategoryIdTarget = taskCategoryIdTarget;
    }

    public String getTaskCategoryNameTarget() {
        return this.taskCategoryNameTarget;
    }
    
    public void setTaskCategoryNameTarget(String taskCategoryNameTarget) {
        this.taskCategoryNameTarget = taskCategoryNameTarget;
    }

    public String getOperatorId() {
        return this.operatorId;
    }
    
    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public String getTargetOperator() {
        return this.targetOperator;
    }
    
    public void setTargetOperator(String targetOperator) {
        this.targetOperator = targetOperator;
    }

    public Date getOperateTime() {
        return this.operateTime;
    }
    
    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }
   








}