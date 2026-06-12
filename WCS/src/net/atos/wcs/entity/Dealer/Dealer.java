package net.atos.wcs.entity.Dealer;

import java.sql.Timestamp;

// default package

/**
 * Dealer entity. @author MyEclipse Persistence Tools
 */

public class Dealer implements java.io.Serializable {

	// Fields

	private String id;
	private String dealerName;
	private String dealerPhone;
	private String dealerAddr;
	private String dealerContactName;//经销商联系人姓名
	private String dealerContactPhone;
	private String dealerEmail;
	private String dealerFafc;
	private String dealerFafcPhone;
	private String dealerDm;
	private String isMaintenance;
	private String isHelpFind;
	private String isHelpGps;
	private String isHelpCollection;
	private String isHelpReturn;
	private String isHelpPhone;
	private String isHelpFv;
	private String isHelpFile;
	private String isHelpCollectionInfo;
	private Timestamp createTime;// 数据创建时间
	private String isModify;

	private String dealerFa;
	private String dealerFc;

	private String dealerFaName;
	private String dealerFcName;
	private String dealerDmName;

	private String dealerFaPhone;
	private String dealerFcPhone;
	private String dealerDmPhone;

	// Constructors

	/** default constructor */
	public Dealer() {
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	/** minimal constructor */
	public Dealer(String dealerId) {
		this.id = dealerId;
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	/** full constructor */
	public Dealer(String dealerId, String dealerName, String dealerPhone, String dealerAddr, String dealerContactPhone, String dealerEmail, String dealerFafc,
			String dealerFafcPhone, String dealerDm, String isMaintenance, String isHelpFind, String isHelpGps, String isHelpCollection, String isHelpReturn, String isHelpPhone,
			String isHelpFv, String isHelpFile, String isHelpCollectionInfo, Timestamp createTime, String isModify) {
		this.id = dealerId;
		this.dealerName = dealerName;
		this.dealerPhone = dealerPhone;
		this.dealerAddr = dealerAddr;
		this.dealerContactPhone = dealerContactPhone;
		this.dealerEmail = dealerEmail;
		this.dealerFafc = dealerFafc;
		this.dealerFafcPhone = dealerFafcPhone;
		this.dealerDm = dealerDm;
		this.isMaintenance = isMaintenance;
		this.isHelpFind = isHelpFind;
		this.isHelpGps = isHelpGps;
		this.isHelpCollection = isHelpCollection;
		this.isHelpReturn = isHelpReturn;
		this.isHelpPhone = isHelpPhone;
		this.isHelpFv = isHelpFv;
		this.isHelpFile = isHelpFile;
		this.isHelpCollectionInfo = isHelpCollectionInfo;
		this.createTime = createTime;
		this.isModify = isModify;
	}

	// Property accessors
	public Dealer(String id, String dealerName, String dealerPhone, String dealerAddr, String dealerContactPhone, String dealerEmail, String dealerFafc, String dealerFafcPhone,
			String dealerDm, String isMaintenance, String isHelpFind, String isHelpGps, String isHelpCollection, String isHelpReturn, String isHelpPhone, String isHelpFv,
			String isHelpFile, String isHelpCollectionInfo, Timestamp createTime, String isModify, String dealerFa, String dealerFc, String dealerFaName, String dealerFcName,
			String dealerDmName, String dealerFaPhone, String dealerFcPhone, String dealerDmPhone) {
		super();
		this.id = id;
		this.dealerName = dealerName;
		this.dealerPhone = dealerPhone;
		this.dealerAddr = dealerAddr;
		this.dealerContactPhone = dealerContactPhone;
		this.dealerEmail = dealerEmail;
		this.dealerFafc = dealerFafc;
		this.dealerFafcPhone = dealerFafcPhone;
		this.dealerDm = dealerDm;
		this.isMaintenance = isMaintenance;
		this.isHelpFind = isHelpFind;
		this.isHelpGps = isHelpGps;
		this.isHelpCollection = isHelpCollection;
		this.isHelpReturn = isHelpReturn;
		this.isHelpPhone = isHelpPhone;
		this.isHelpFv = isHelpFv;
		this.isHelpFile = isHelpFile;
		this.isHelpCollectionInfo = isHelpCollectionInfo;
		this.createTime = createTime;
		this.isModify = isModify;
		this.dealerFa = dealerFa;
		this.dealerFc = dealerFc;
		this.dealerFaName = dealerFaName;
		this.dealerFcName = dealerFcName;
		this.dealerDmName = dealerDmName;
		this.dealerFaPhone = dealerFaPhone;
		this.dealerFcPhone = dealerFcPhone;
		this.dealerDmPhone = dealerDmPhone;
	}

	public Dealer(String id, String dealerName, String dealerPhone, String dealerAddr, String dealerContactName, String dealerContactPhone, String dealerEmail, String dealerFafc,
			String dealerFafcPhone, String dealerDm, String isMaintenance, String isHelpFind, String isHelpGps, String isHelpCollection, String isHelpReturn, String isHelpPhone,
			String isHelpFv, String isHelpFile, String isHelpCollectionInfo, Timestamp createTime, String isModify, String dealerFa, String dealerFc, String dealerFaName,
			String dealerFcName, String dealerDmName, String dealerFaPhone, String dealerFcPhone, String dealerDmPhone) {
		super();
		this.id = id;
		this.dealerName = dealerName;
		this.dealerPhone = dealerPhone;
		this.dealerAddr = dealerAddr;
		this.dealerContactName = dealerContactName;
		this.dealerContactPhone = dealerContactPhone;
		this.dealerEmail = dealerEmail;
		this.dealerFafc = dealerFafc;
		this.dealerFafcPhone = dealerFafcPhone;
		this.dealerDm = dealerDm;
		this.isMaintenance = isMaintenance;
		this.isHelpFind = isHelpFind;
		this.isHelpGps = isHelpGps;
		this.isHelpCollection = isHelpCollection;
		this.isHelpReturn = isHelpReturn;
		this.isHelpPhone = isHelpPhone;
		this.isHelpFv = isHelpFv;
		this.isHelpFile = isHelpFile;
		this.isHelpCollectionInfo = isHelpCollectionInfo;
		this.createTime = createTime;
		this.isModify = isModify;
		this.dealerFa = dealerFa;
		this.dealerFc = dealerFc;
		this.dealerFaName = dealerFaName;
		this.dealerFcName = dealerFcName;
		this.dealerDmName = dealerDmName;
		this.dealerFaPhone = dealerFaPhone;
		this.dealerFcPhone = dealerFcPhone;
		this.dealerDmPhone = dealerDmPhone;
	}

	public String getDealerContactName() {
		return dealerContactName;
	}

	public void setDealerContactName(String dealerContactName) {
		this.dealerContactName = dealerContactName;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String dealerId) {
		this.id = dealerId;
	}

	public String getDealerName() {
		return this.dealerName;
	}

	public void setDealerName(String dealerName) {
		this.dealerName = dealerName;
	}

	public String getDealerPhone() {
		return this.dealerPhone;
	}

	public void setDealerPhone(String dealerPhone) {
		this.dealerPhone = dealerPhone;
	}

	public String getDealerAddr() {
		return this.dealerAddr;
	}

	public void setDealerAddr(String dealerAddr) {
		this.dealerAddr = dealerAddr;
	}

	public String getDealerContactPhone() {
		return this.dealerContactPhone;
	}

	public void setDealerContactPhone(String dealerContactPhone) {
		this.dealerContactPhone = dealerContactPhone;
	}

	public String getDealerEmail() {
		return this.dealerEmail;
	}

	public void setDealerEmail(String dealerEmail) {
		this.dealerEmail = dealerEmail;
	}

	public String getDealerFafc() {
		return this.dealerFafc;
	}

	public void setDealerFafc(String dealerFafc) {
		this.dealerFafc = dealerFafc;
	}

	public String getDealerFafcPhone() {
		return this.dealerFafcPhone;
	}

	public void setDealerFafcPhone(String dealerFafcPhone) {
		this.dealerFafcPhone = dealerFafcPhone;
	}

	public String getDealerDm() {
		return this.dealerDm;
	}

	public void setDealerDm(String dealerDm) {
		this.dealerDm = dealerDm;
	}

	public String getIsMaintenance() {
		return this.isMaintenance;
	}

	public void setIsMaintenance(String isMaintenance) {
		this.isMaintenance = isMaintenance;
	}

	public String getIsHelpFind() {
		return this.isHelpFind;
	}

	public void setIsHelpFind(String isHelpFind) {
		this.isHelpFind = isHelpFind;
	}

	public String getIsHelpGps() {
		return this.isHelpGps;
	}

	public void setIsHelpGps(String isHelpGps) {
		this.isHelpGps = isHelpGps;
	}

	public String getIsHelpCollection() {
		return this.isHelpCollection;
	}

	public void setIsHelpCollection(String isHelpCollection) {
		this.isHelpCollection = isHelpCollection;
	}

	public String getIsHelpReturn() {
		return this.isHelpReturn;
	}

	public void setIsHelpReturn(String isHelpReturn) {
		this.isHelpReturn = isHelpReturn;
	}

	public String getIsHelpPhone() {
		return this.isHelpPhone;
	}

	public void setIsHelpPhone(String isHelpPhone) {
		this.isHelpPhone = isHelpPhone;
	}

	public String getIsHelpFv() {
		return this.isHelpFv;
	}

	public void setIsHelpFv(String isHelpFv) {
		this.isHelpFv = isHelpFv;
	}

	public String getIsHelpFile() {
		return this.isHelpFile;
	}

	public void setIsHelpFile(String isHelpFile) {
		this.isHelpFile = isHelpFile;
	}

	public String getIsHelpCollectionInfo() {
		return this.isHelpCollectionInfo;
	}

	public void setIsHelpCollectionInfo(String isHelpCollectionInfo) {
		this.isHelpCollectionInfo = isHelpCollectionInfo;
	}

	public Timestamp getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getIsModify() {
		return this.isModify;
	}

	public void setIsModify(String isModify) {
		this.isModify = isModify;
	}

	public String getDealerFa() {
		return dealerFa;
	}

	public void setDealerFa(String dealerFa) {
		this.dealerFa = dealerFa;
	}

	public String getDealerFc() {
		return dealerFc;
	}

	public void setDealerFc(String dealerFc) {
		this.dealerFc = dealerFc;
	}

	public String getDealerFaName() {
		return dealerFaName;
	}

	public void setDealerFaName(String dealerFaName) {
		this.dealerFaName = dealerFaName;
	}

	public String getDealerFcName() {
		return dealerFcName;
	}

	public void setDealerFcName(String dealerFcName) {
		this.dealerFcName = dealerFcName;
	}

	public String getDealerDmName() {
		return dealerDmName;
	}

	public void setDealerDmName(String dealerDmName) {
		this.dealerDmName = dealerDmName;
	}

	public String getDealerFaPhone() {
		return dealerFaPhone;
	}

	public void setDealerFaPhone(String dealerFaPhone) {
		this.dealerFaPhone = dealerFaPhone;
	}

	public String getDealerFcPhone() {
		return dealerFcPhone;
	}

	public void setDealerFcPhone(String dealerFcPhone) {
		this.dealerFcPhone = dealerFcPhone;
	}

	public String getDealerDmPhone() {
		return dealerDmPhone;
	}

	public void setDealerDmPhone(String dealerDmPhone) {
		this.dealerDmPhone = dealerDmPhone;
	}

}