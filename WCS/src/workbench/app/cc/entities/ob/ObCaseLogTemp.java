package workbench.app.cc.entities.ob;

import java.sql.Timestamp;

public class ObCaseLogTemp implements java.io.Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -3815867443824930281L;
	private String caseId;
	private Timestamp recordTime;
	private int flag;
	public ObCaseLogTemp(){}
	public ObCaseLogTemp(String caseId,Timestamp recordTime,int flag){
		this.caseId=caseId;
		this.recordTime=recordTime;
		this.flag=flag;
	}
	
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public Timestamp getRecordTime() {
		return recordTime;
	}
	public void setRecordTime(Timestamp recordTime) {
		this.recordTime = recordTime;
	}
	public int getFlag() {
		return flag;
	}
	public void setFlag(int flag) {
		this.flag = flag;
	}

}