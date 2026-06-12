package workbench.apps.cc.functions.triad;

import workbench.app.cc.entities.generated.TriadRecord;

public class TriadRecordBean {

	private String[] recordLine;

	private int recordLineNo;

	private TriadRecord record;

	private String updateFlag;

	public String[] getRecordLine() {
		return recordLine;
	}

	public void setRecordLine(String[] recordLine) {
		this.recordLine = recordLine;
	}

	public int getRecordLineNo() {
		return recordLineNo;
	}

	public void setRecordLineNo(int recordLineNo) {
		this.recordLineNo = recordLineNo;
	}

	public TriadRecord getRecord() {
		return record;
	}

	public void setRecord(TriadRecord record) {
		this.record = record;
	}

	public String getUpdateFlag() {
		return updateFlag;
	}

	public void setUpdateFlag(String updateFlag) {
		this.updateFlag = updateFlag;
	}

}
