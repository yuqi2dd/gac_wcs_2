package net.atos.wcs.entity.outAutoAssign;

import java.util.Date;

/**
 * 导出/下载操作日志实体类
 */
public class ExportDownloadLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String functionName;        // 功能名称
    private String functionCode;        // 功能代码
    private String operatorId;          // 操作用户ID
    private String operatorName;        // 操作用户姓名
    private String positionId;          // 岗位ID
    private Date operationTime;         // 操作时间
    private String ipAddress;           // IP地址
    private String userAgent;           // 用户代理（浏览器信息）
    private Date createTime;            // 创建时间

    public ExportDownloadLog() {
    }

    public ExportDownloadLog(String id, String functionName, String functionCode, String fileName,
                             String operatorId, String operatorName, String positionId, String positionName,
                             Date operationTime, String ipAddress, String userAgent, Date createTime) {
        this.id = id;
        this.functionName = functionName;
        this.functionCode = functionCode;
        this.operatorId = operatorId;
        this.operatorName = operatorName;
        this.positionId = positionId;
        this.operationTime = operationTime;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.createTime = createTime;
    }

    // Property accessors
    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFunctionName() {
        return this.functionName;
    }

    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }

    public String getFunctionCode() {
        return this.functionCode;
    }

    public void setFunctionCode(String functionCode) {
        this.functionCode = functionCode;
    }

    public String getOperatorId() {
        return this.operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public String getOperatorName() {
        return this.operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getPositionId() {
        return this.positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public Date getOperationTime() {
        return this.operationTime;
    }

    public void setOperationTime(Date operationTime) {
        this.operationTime = operationTime;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
