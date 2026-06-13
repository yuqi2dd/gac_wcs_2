package com.worldline.wcs.web.system.sensitiveoperation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "APP_SENSITIVE_HIS")
public class AppSensitiveHis {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "MODLE_TYPE")
    private String modelType;

    @Column(name = "OPERATE_TYPE")
    private String operateType;

    @Column(name = "OPERATOR")
    private String operator;

    @Column(name = "OPERATE_TIME")
    private Date operateTime;

    @Column(name = "CONTENT")
    private String content;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }
    public String getOperateType() { return operateType; }
    public void setOperateType(String operateType) { this.operateType = operateType; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public Date getOperateTime() { return operateTime; }
    public void setOperateTime(Date operateTime) { this.operateTime = operateTime; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
