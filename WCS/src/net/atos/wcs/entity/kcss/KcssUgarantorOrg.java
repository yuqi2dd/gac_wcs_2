package net.atos.wcs.entity.kcss;

import java.io.Serializable;
import java.util.Date;

/**
 * 职责：机构保证人数据库映射对象(WCS_COLLATERAL_ENTERPRISE_DIM)
 *
 * @author linjl
 *
 */
public class KcssUgarantorOrg implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 经销商ID(DLR_ID)
	 */
	private Long dlrId;

	/**
	 * 保证人(机构)公司名称(ENTERPRISE_NAME)
	 */
	private String enterpriseName;

	/**
	 * 统一社会信用代码(UNIFIED_SOCIAL_CREDIT_CODE)
	 */
	private String unifiedSocialCreditCode;

	/**
	 * 详细地址(ADDRESS)
	 */
	private String address;

	/**
	 * 法人代表姓名(NAME)
	 */
	private String name;

	/**
	 * 法定代表人证件号(ID_NO)
	 */
	private String idNo;

	/**
	 * 法定代表人联系电话(CONTACT_PHONE)
	 */
	private String contactPhone;
	public KcssUgarantorOrg(){
	}

	public Long getDlrId(){
		return this.dlrId;
	}

	public void setDlrId(Long dlrId){
		this.dlrId = dlrId;
	}
	
	public String getEnterpriseName(){
		return this.enterpriseName;
	}

	public void setEnterpriseName(String enterpriseName){
		this.enterpriseName = enterpriseName;
	}
	
	public String getUnifiedSocialCreditCode(){
		return this.unifiedSocialCreditCode;
	}

	public void setUnifiedSocialCreditCode(String unifiedSocialCreditCode){
		this.unifiedSocialCreditCode = unifiedSocialCreditCode;
	}
	
	public String getAddress(){
		return this.address;
	}

	public void setAddress(String address){
		this.address = address;
	}
	
	public String getName(){
		return this.name;
	}

	public void setName(String name){
		this.name = name;
	}
	
	public String getIdNo(){
		return this.idNo;
	}

	public void setIdNo(String idNo){
		this.idNo = idNo;
	}
	
	public String getContactPhone(){
		return this.contactPhone;
	}

	public void setContactPhone(String contactPhone){
		this.contactPhone = contactPhone;
	}
}