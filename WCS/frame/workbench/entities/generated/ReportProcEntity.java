package workbench.entities.generated;

import java.sql.Timestamp;
import java.util.Date;

public class ReportProcEntity {
private String id;
private String reportProcName;
private String result;
private Date bizDate;
private Timestamp executeTime;
public Date getBizDate() {
	return bizDate;
}
public void setBizDate(Date bizDate) {
	this.bizDate = bizDate;
}
public Timestamp getExecuteTime() {
	return executeTime;
}
public void setExecuteTime(Timestamp executeTime) {
	this.executeTime = executeTime;
}
public String getId() {
	return id;
}
public void setId(String _id) {
	id = _id;
}
public String getReportProcName() {
	return reportProcName;
}
public void setReportProcName(String reportProcName) {
	this.reportProcName = reportProcName;
}
public String getResult() {
	return result;
}
public void setResult(String result) {
	this.result = result;
}


}
