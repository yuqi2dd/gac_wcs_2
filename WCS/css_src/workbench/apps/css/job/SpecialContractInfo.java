package workbench.apps.css.job;

import java.util.Date;

public class SpecialContractInfo {

	private String contractNo;
	private String specialCode;
	private String specialPhaseCode;

	private String reason;
	private Date date;
	private String user;

	private String validFlag;

	private SpecialContractInfo(String contractNo, String specialCode, String specialPhaseCode, String reason, Date date, String user, boolean isValid) {
		super();
		this.contractNo = contractNo;
		this.specialCode = specialCode;
		this.specialPhaseCode = specialPhaseCode;
		this.reason = reason;
		this.date = date;
		this.user = user;
		this.validFlag = (isValid ? "Y" : "N");
	}

	public static SpecialContractInfo addMaCase(String contractNo, String specialPhaseCode, String reason, String user) {
		return new SpecialContractInfo(contractNo, "MA", specialPhaseCode, reason, new Date(), user, true);
	}

	public static SpecialContractInfo remMaCase(String contractNo, String specialPhaseCode, String reason, String user) {
		return new SpecialContractInfo(contractNo, "MA", specialPhaseCode, reason, new Date(), user, false);
	}

	public String getValidFlag() {
		return validFlag;
	}

	public String getContractNo() {
		return contractNo;
	}

	public String getSpecialCode() {
		return specialCode;
	}

	public String getReason() {
		return reason;
	}

	public String getSpecialPhaseCode() {
		return specialPhaseCode;
	}

	public Date getDate() {
		return date;
	}

	public String getUser() {
		return user;
	}

}
