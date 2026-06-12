package net.atos.wcs.entity.carInfo;

import java.sql.Timestamp;

// default package

/**
 * CarInfoImportLog entity. @author MyEclipse Persistence Tools
 */

public class CarInfoImportLog implements java.io.Serializable {

	// Fields

	private String id;
	private String contractNo;
	private String vehicleNo;
	private String vinNbr;
	private String engineNo;
	private String impUser;
	private Timestamp createTime;// 数据创建时间
	private String impFilename;

	// Constructors

	/** default constructor */
	public CarInfoImportLog() {
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	/** full constructor */
	public CarInfoImportLog(String contractNo, String vehicleNo, String vinNbr, String engineNo, String impUser, Timestamp createTime, String impFilename) {
		this.createTime = new Timestamp(System.currentTimeMillis());
		
		this.contractNo = contractNo;
		this.vehicleNo = vehicleNo;
		this.vinNbr = vinNbr;
		this.engineNo = engineNo;
		this.impUser = impUser;
		this.createTime = createTime;
		this.impFilename = impFilename;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getContractNo() {
		return this.contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getVehicleNo() {
		return this.vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getVinNbr() {
		return this.vinNbr;
	}

	public void setVinNbr(String vinNbr) {
		this.vinNbr = vinNbr;
	}

	public String getEngineNo() {
		return this.engineNo;
	}

	public void setEngineNo(String engineNo) {
		this.engineNo = engineNo;
	}

	public String getImpUser() {
		return this.impUser;
	}

	public void setImpUser(String impUser) {
		this.impUser = impUser;
	}

	public Timestamp getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getImpFilename() {
		return this.impFilename;
	}

	public void setImpFilename(String impFilename) {
		this.impFilename = impFilename;
	}

}