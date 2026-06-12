package workbench.app.cc.entities.generated;

import java.sql.Timestamp;

public class CreditInfoQueryRequest implements java.io.Serializable {

	private static final long serialVersionUID = -8983250806426449224L;

	private CreditInfoQueryRequestId id;

	private String idType;

	private String reason;

	private Timestamp requestTime;

	private Timestamp responseTime;
	
	private int requestFlag;
	
	private String group;
	
	private String userId;

	public CreditInfoQueryRequest(){}
	
	public CreditInfoQueryRequest(CreditInfoQueryRequestId id, String idType,
			String reason, Timestamp requestTime, Timestamp responseTime, int requestFlag, String group) {
		super();
		this.id = id;
		this.idType = idType;
		this.reason = reason;
		this.requestTime = requestTime;
		this.responseTime = responseTime;
		this.requestFlag = requestFlag;
		this.group = group;
	}

	public CreditInfoQueryRequestId getId() {
		return id;
	}

	public void setId(CreditInfoQueryRequestId id) {
		this.id = id;
	}

	public String getIdType() {
		return idType;
	}

	public void setIdType(String idType) {
		this.idType = idType;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Timestamp getRequestTime() {
		return requestTime;
	}

	public void setRequestTime(Timestamp requestTime) {
		this.requestTime = requestTime;
	}

	public Timestamp getResponseTime() {
		return responseTime;
	}

	public void setResponseTime(Timestamp responseTime) {
		this.responseTime = responseTime;
	}

	public int getRequestFlag() {
		return requestFlag;
	}

	public void setRequestFlag(int requestFlag) {
		this.requestFlag = requestFlag;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

}
