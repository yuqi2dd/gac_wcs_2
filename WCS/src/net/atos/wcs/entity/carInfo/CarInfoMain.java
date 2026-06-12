package net.atos.wcs.entity.carInfo;

import java.sql.Timestamp;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;

// default package

/**
 * CarInfoMain entity. @author MyEclipse Persistence Tools
 */

public class CarInfoMain implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private String contractNo;
	private String vehicleNo;
	private String vinNbr;
	private String engineNo;
	private String assetModelDsc;
	private String carColor;
	private Timestamp createTime;// 数据创建时间

	// Constructors

	/** default constructor */
	public CarInfoMain() {
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	public CarInfoMain(CarInfo carInfo) {
		this.caseId = carInfo.getCaseId();
		this.contractNo = carInfo.getContractNo();
		this.vehicleNo = carInfo.getVehicleNo();
		this.vinNbr = carInfo.getVinNbr();
		this.engineNo = carInfo.getEngineNo();
		this.assetModelDsc = carInfo.getAssetModelDsc();

		this.createTime = new Timestamp(System.currentTimeMillis());
	}
	public CarInfoMain(CaseSumNew casesum) {
		this.caseId = casesum.getCaseId();
		this.contractNo = casesum.getContractNo();
		this.vehicleNo = casesum.getVehicleRegNbr();
		this.vinNbr = casesum.getVinNbr();
		this.engineNo = casesum.getEngineNo();
		this.assetModelDsc = casesum.getAssetModelDsc();

		this.createTime = new Timestamp(System.currentTimeMillis());
	}
	public CarInfoMain(CaseSumNew casesum,String carColor) {
		this.caseId = casesum.getCaseId();
		this.contractNo = casesum.getContractNo();
		this.vehicleNo = casesum.getVehicleRegNbr();
		this.vinNbr = casesum.getVinNbr();
		this.engineNo = casesum.getEngineNo();
		this.assetModelDsc = casesum.getAssetModelDsc();
		this.carColor = carColor;

		this.createTime = new Timestamp(System.currentTimeMillis());
	}
	public CarInfoMain(ContractSum casesum,String carColor) {
		this.caseId = casesum.getCaseId();
		this.contractNo = casesum.getContractNo();
		this.vehicleNo = casesum.getVehicleRegNbr();
		this.vinNbr = casesum.getVinNbr();
		this.engineNo = casesum.getEngineNo();
		this.assetModelDsc = casesum.getAssetModelDsc();
		this.carColor = carColor;
		
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	/** minimal constructor */
	public CarInfoMain(String caseId, String contractNo) {
		this.caseId = caseId;
		this.contractNo = contractNo;

		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	/** full constructor */
	public CarInfoMain(String caseId, String contractNo, String vehicleNo, String vinNbr, String engineNo, Timestamp createTime, String assetModelDsc) {
		this.caseId = caseId;
		this.contractNo = contractNo;
		this.vehicleNo = vehicleNo;
		this.vinNbr = vinNbr;
		this.engineNo = engineNo;
		this.createTime = createTime;
		this.assetModelDsc = assetModelDsc;

		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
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

	public Timestamp getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getAssetModelDsc() {
		return this.assetModelDsc;
	}

	public void setAssetModelDsc(String assetModelDsc) {
		this.assetModelDsc = assetModelDsc;
	}

	public String getCarColor() {
		return carColor;
	}

	public void setCarColor(String carColor) {
		this.carColor = carColor;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

}