package workbench.apps.css.functions.ccs.server;

public class RecordRequest {

	private String contractNo;
	private String ccsUserId;
	private String fromSystem;
	
	public String getCcsUserId() {
		return ccsUserId;
	}
	public void setCcsUserId(String ccsUserId) {
		this.ccsUserId = ccsUserId;
	}
	public String getFromSystem() {
		return fromSystem;
	}
	public void setFromSystem(String fromSystem) {
		this.fromSystem = fromSystem;
	}
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
}
