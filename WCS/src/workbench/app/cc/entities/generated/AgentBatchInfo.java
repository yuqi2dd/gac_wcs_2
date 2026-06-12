package workbench.app.cc.entities.generated;

import java.math.BigDecimal;
import java.util.Date;

public class AgentBatchInfo implements java.io.Serializable {
	private String batchId;
	private AgentBatch agentBatch;
	private String batchCreateMonth;
	private Date batchCreateDate;
	private String bank;
	private String agentCode;
	private Integer batchNumber;
	private Integer hand;
	private BigDecimal placAmt;
	private Integer placNum;
	
	public AgentBatchInfo() {
    }
	
	public AgentBatchInfo(String batchId, AgentBatch agentBatch,
			String batchCreateMonth, Date batchCreateDate, String bank,
			String agentCode, Integer batchNumber, Integer hand,
			BigDecimal placAmt, Integer placNum) {
		super();
		this.batchId = batchId;
		this.agentBatch = agentBatch;
		this.batchCreateMonth = batchCreateMonth;
		this.batchCreateDate = batchCreateDate;
		this.bank = bank;
		this.agentCode = agentCode;
		this.batchNumber = batchNumber;
		this.hand = hand;
		this.placAmt = placAmt;
		this.placNum = placNum;
	}



	public String getBatchId() {
		return batchId;
	}

	public void setBatchId(String batchId) {
		this.batchId = batchId;
	}

	public AgentBatch getAgentBatch() {
		return agentBatch;
	}

	public void setAgentBatch(AgentBatch agentBatch) {
		this.agentBatch = agentBatch;
	}

	public Date getBatchCreateDate() {
		return batchCreateDate;
	}

	public void setBatchCreateDate(Date batchCreateDate) {
		this.batchCreateDate = batchCreateDate;
	}

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getAgentCode() {
		return agentCode;
	}

	public void setAgentCode(String agentCode) {
		this.agentCode = agentCode;
	}

	public Integer getBatchNumber() {
		return batchNumber;
	}

	public void setBatchNumber(Integer batchNumber) {
		this.batchNumber = batchNumber;
	}

	public Integer getHand() {
		return hand;
	}

	public void setHand(Integer hand) {
		this.hand = hand;
	}

	public BigDecimal getPlacAmt() {
		return placAmt;
	}

	public void setPlacAmt(BigDecimal placAmt) {
		this.placAmt = placAmt;
	}

	public Integer getPlacNum() {
		return placNum;
	}

	public void setPlacNum(Integer placNum) {
		this.placNum = placNum;
	}

	public String getBatchCreateMonth() {
		return batchCreateMonth;
	}

	public void setBatchCreateMonth(String batchCreateMonth) {
		this.batchCreateMonth = batchCreateMonth;
	}
    
}
