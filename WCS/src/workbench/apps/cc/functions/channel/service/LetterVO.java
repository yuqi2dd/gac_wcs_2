package workbench.apps.cc.functions.channel.service;

import java.math.BigDecimal;
import java.util.Date;

public class LetterVO implements IManualLetterVO {
	
	// manual input fields
	private String crdnbr;
	private String sendAddr;	// 实际发送地址
	private String sendCity;	// 实际发送城市
	private String sendZip;		// 实际发送邮编
	private String deliveryMethod;
	private String addrType;
	private String templateId;
	
	// system fields
	private Date createdDate;	
	
	private String acctnbr;
	private BigDecimal acctoutbalrmb;
	private BigDecimal acctoutbal;
	private BigDecimal acctamtoaurmb;
	private BigDecimal acctamtoau;
	
	private Date crddtopen;
	
	private String custlname;
	private String custidnbr;
	private String custmcity;
	private String custmzip;
	private String custmaddr;	// 通讯地址
	private String custraddr;	// 户籍地址
	private String custaddr;	// 住宅地址
	private String custempaddr;	// 单位地址
	private String custmphone;
	private String custrfmblp;
	
	private String letterType;
	private String collectionPhone;
	private String contact;
	private String caseHandler;
	private String letterCode;
	private String letterOrderCode;	
	
	public Date getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	public String getAcctnbr() {
		return acctnbr;
	}
	public void setAcctnbr(String acctnbr) {
		this.acctnbr = acctnbr;
	}
	public BigDecimal getAcctoutbalrmb() {
		return acctoutbalrmb;
	}
	public void setAcctoutbalrmb(BigDecimal acctoutbalrmb) {
		this.acctoutbalrmb = acctoutbalrmb;
	}
	public BigDecimal getAcctoutbal() {
		return acctoutbal;
	}
	public void setAcctoutbal(BigDecimal acctoutbal) {
		this.acctoutbal = acctoutbal;
	}
	public BigDecimal getAcctamtoaurmb() {
		return acctamtoaurmb;
	}
	public void setAcctamtoaurmb(BigDecimal acctamtoaurmb) {
		this.acctamtoaurmb = acctamtoaurmb;
	}
	public BigDecimal getAcctamtoau() {
		return acctamtoau;
	}
	public void setAcctamtoau(BigDecimal acctamtoau) {
		this.acctamtoau = acctamtoau;
	}
	public Date getCrddtopen() {
		return crddtopen;
	}
	public void setCrddtopen(Date crddtopen) {
		this.crddtopen = crddtopen;
	}
	public String getCustlname() {
		return custlname;
	}
	public void setCustlname(String custlname) {
		this.custlname = custlname;
	}
	public String getCustidnbr() {
		return custidnbr;
	}
	public void setCustidnbr(String custidnbr) {
		this.custidnbr = custidnbr;
	}
	public String getCustmcity() {
		return custmcity;
	}
	public void setCustmcity(String custmcity) {
		this.custmcity = custmcity;
	}
	public String getCustmzip() {
		return custmzip;
	}
	public void setCustmzip(String custmzip) {
		this.custmzip = custmzip;
	}
	public String getCustmaddr() {
		return custmaddr;
	}
	public void setCustmaddr(String custmaddr) {
		this.custmaddr = custmaddr;
	}
	public String getCustraddr() {
		return custraddr;
	}
	public void setCustraddr(String custraddr) {
		this.custraddr = custraddr;
	}
	public String getCustaddr() {
		return custaddr;
	}
	public void setCustaddr(String custaddr) {
		this.custaddr = custaddr;
	}
	public String getCustempaddr() {
		return custempaddr;
	}
	public void setCustempaddr(String custempaddr) {
		this.custempaddr = custempaddr;
	}
	public String getCustmphone() {
		return custmphone;
	}
	public void setCustmphone(String custmphone) {
		this.custmphone = custmphone;
	}
	public String getCustrfmblp() {
		return custrfmblp;
	}
	public void setCustrfmblp(String custrfmblp) {
		this.custrfmblp = custrfmblp;
	}
	public String getCollectionPhone() {
		return collectionPhone;
	}
	public void setCollectionPhone(String collectionPhone) {
		this.collectionPhone = collectionPhone;
	}
	public String getContact() {
		return contact;
	}
	public void setContact(String contact) {
		this.contact = contact;
	}
	public String getCaseHandler() {
		return caseHandler;
	}
	public void setCaseHandler(String caseHandler) {
		this.caseHandler = caseHandler;
	}
	public String getLetterCode() {
		return letterCode;
	}
	public void setLetterCode(String letterCode) {
		this.letterCode = letterCode;
	}
	public String getLetterOrderCode() {
		return letterOrderCode;
	}
	public void setLetterOrderCode(String letterOrderCode) {
		this.letterOrderCode = letterOrderCode;
	}
	
	/* implement manual letter vo */
	public String getCrdnbr() {
		return crdnbr;
	}
	public void setCrdnbr(String crdnbr) {
		this.crdnbr = crdnbr;
	}	
	public String getDeliveryMethod() {
		return deliveryMethod;
	}
	public void setDeliveryMethod(String deliveryMethod) {
		this.deliveryMethod = deliveryMethod;
	}
	public String getLetterType() {
		return letterType;
	}
	public void setLetterType(String letterType) {
		this.letterType = letterType;
	}
	public String getAddrType() {
		return addrType;
	}
	public void setAddrType(String addrType) {
		this.addrType = addrType;
	}
	public String getTemplateId() {
		return templateId;
	}
	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}
	public String getSendAddr() {
		return sendAddr;
	}
	public void setSendAddr(String sendAddr) {
		this.sendAddr = sendAddr;
	}
	public String getSendCity() {
		return sendCity;
	}
	public void setSendCity(String sendCity) {
		this.sendCity = sendCity;
	}
	public String getSendZip() {
		return sendZip;
	}
	public void setSendZip(String sendZip) {
		this.sendZip = sendZip;
	}
	
}
