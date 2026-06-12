package workbench.apps.css.entities.generated;

import java.sql.Timestamp;

public class CreditRate {
	private String configId;
	private Integer creditYear;
	private float creditRate;
	private Timestamp modifyTime;
	private String operateUserId;

	public String getConfigId() {
		return configId;
	}
	public void setConfigId(String configId) {
		this.configId = configId;
	}
	public Integer getCreditYear() {
		return creditYear;
	}
	public void setCreditYear(Integer creditYear) {
		this.creditYear = creditYear;
	}
	public float getCreditRate() {
		return creditRate;
	}
	public void setCreditRate(float creditRate) {
		this.creditRate = creditRate;
	}
	public Timestamp getModifyTime() {
		return modifyTime;
	}
	public void setModifyTime(Timestamp modifyTime) {
		this.modifyTime = modifyTime;
	}
	public String getOperateUserId() {
		return operateUserId;
	}
	public void setOperateUserId(String operateUserId) {
		this.operateUserId = operateUserId;
	}
	
}