package workbench.app.cc.entities.generated;

import java.util.Date;

public class TriadRecord {

	private String caseId;
	
	private String custEntityId;
	
	private String acctEntityId;
	
	private String banknbr;

	private String acctnbr;
	
	private String custnbr;

	private Integer scenarioId;

	private String fixedAction1;

	private String fixedAction2;

	private String timedAction1;

	private String timedAction2;

	private String timedAction3;

	private String catchUpControl;

	private String timedAction4;

	private String timedAction5;

	private Integer reclassReason;

	private Integer reclassIndicator;

	private Date triadRecordDate;
	
	public TriadRecord(){
		super();
	}

	public TriadRecord(String custnbr, String acctnbr, Integer scenarioId) {
		super();
		this.custnbr = custnbr;
		this.acctnbr = acctnbr;
		this.scenarioId = scenarioId;
	}

	public String getCustnbr() {
		return custnbr;
	}

	public void setCustnbr(String custnbr) {
		this.custnbr = custnbr;
	}

	public String getAcctnbr() {
		return acctnbr;
	}

	public void setAcctnbr(String acctnbr) {
		this.acctnbr = acctnbr;
	}

	public Integer getScenarioId() {
		return scenarioId;
	}

	public void setScenarioId(Integer scenarioId) {
		this.scenarioId = scenarioId;
	}

	public String getFixedAction1() {
		return fixedAction1;
	}

	public void setFixedAction1(String fixedAction1) {
		this.fixedAction1 = fixedAction1;
	}

	public String getFixedAction2() {
		return fixedAction2;
	}

	public void setFixedAction2(String fixedAction2) {
		this.fixedAction2 = fixedAction2;
	}

	public String getTimedAction1() {
		return timedAction1;
	}

	public void setTimedAction1(String timedAction1) {
		this.timedAction1 = timedAction1;
	}

	public String getTimedAction2() {
		return timedAction2;
	}

	public void setTimedAction2(String timedAction2) {
		this.timedAction2 = timedAction2;
	}

	public String getTimedAction3() {
		return timedAction3;
	}

	public void setTimedAction3(String timedAction3) {
		this.timedAction3 = timedAction3;
	}

	public String getCatchUpControl() {
		return catchUpControl;
	}

	public void setCatchUpControl(String catchUpControl) {
		this.catchUpControl = catchUpControl;
	}

	public String getTimedAction4() {
		return timedAction4;
	}

	public void setTimedAction4(String timedAction4) {
		this.timedAction4 = timedAction4;
	}

	public String getTimedAction5() {
		return timedAction5;
	}

	public void setTimedAction5(String timedAction5) {
		this.timedAction5 = timedAction5;
	}

	public Integer getReclassReason() {
		return reclassReason;
	}

	public void setReclassReason(Integer reclassReason) {
		this.reclassReason = reclassReason;
	}

	public Integer getReclassIndicator() {
		return reclassIndicator;
	}

	public void setReclassIndicator(Integer reclassIndicator) {
		this.reclassIndicator = reclassIndicator;
	}

	public Date getTriadRecordDate() {
		return triadRecordDate;
	}

	public void setTriadRecordDate(Date triadRecordDate) {
		this.triadRecordDate = triadRecordDate;
	}

	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getCustEntityId() {
		return custEntityId;
	}

	public void setCustEntityId(String custEntityId) {
		this.custEntityId = custEntityId;
	}

	public String getAcctEntityId() {
		return acctEntityId;
	}

	public void setAcctEntityId(String acctEntityId) {
		this.acctEntityId = acctEntityId;
	}

	public String getBanknbr() {
		return banknbr;
	}

	public void setBanknbr(String banknbr) {
		this.banknbr = banknbr;
	}

}
