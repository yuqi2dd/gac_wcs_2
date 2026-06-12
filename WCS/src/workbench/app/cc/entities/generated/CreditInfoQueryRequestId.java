package workbench.app.cc.entities.generated;

import workbench.core.model.ds.AbstractCompositePK;

public class CreditInfoQueryRequestId extends AbstractCompositePK implements java.io.Serializable {

	private static final long serialVersionUID = -2911442444284223462L;

	private String custName;

	private String custId;
	
	public CreditInfoQueryRequestId() {}
	
	public CreditInfoQueryRequestId(String custName, String custId) {
		this.custName = custName;
		this.custId = custId;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

}
