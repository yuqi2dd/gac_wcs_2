package net.atos.wcs.entity.kcss;

/**
 * 职责：经销商数据库映射对象(WCS_DEALER_DIM)
 *
 * @author linjl
 *
 */
public class KcssDealer implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 经销商名称(DLR_NAME)
	 */
	private String dlrName;

	/**
	 * 经销商唯一ID(DLR_ID)
	 */
	private Long dlrId;

	/**
	 * 统一社会信用代码(UNIFIED_SOCIAL_CREDIT_CODE)
	 */
	private String unifiedSocialCreditCode;

	/**
	 * 注册地址(REGISTERED_ADDRESS)
	 */
	private String registeredAddress;

	/**
	 * 联系电话(CONTACT_PHONE)
	 */
	private String contactPhone;

	/**
	 * 法人代表(CORPORATE_REPRESENTATIVE)
	 */
	private String corporateRepresentative;

	/**
	 * 法定代表人证件号(ID_NO)
	 */
	private String idNo;

	/**
	 * 法定代表人联系电话(COR_CONTACT_PHONE)
	 */
	private String corContactPhone;

	/**
	 * 所属集团名称(NAME)
	 */
	private String name;

	/**
	 * 所属集团编号(GROUP_CODE)
	 */
	private String groupCode;

	/**
	 * 经销商代码(DLR_CODE)
	 */
	private String dlrCode;

	/**
	 * 主机厂名称(DIST_NAME)
	 */
	private String distName;

	/**
	 * 保证金余额(SURETY_BALANCE)
	 */
	private Double suretyBalance;
	public KcssDealer(){
	}

	public String getDlrName(){
		return this.dlrName;
	}

	public void setDlrName(String dlrName){
		this.dlrName = dlrName;
	}
	
	public Long getDlrId(){
		return this.dlrId;
	}

	public void setDlrId(Long dlrId){
		this.dlrId = dlrId;
	}

	public Long getId(){
		return this.dlrId;
	}

	public void setId(Long dlrId){
		this.dlrId = dlrId;
	}
	
	public String getUnifiedSocialCreditCode(){
		return this.unifiedSocialCreditCode;
	}

	public void setUnifiedSocialCreditCode(String unifiedSocialCreditCode){
		this.unifiedSocialCreditCode = unifiedSocialCreditCode;
	}
	
	public String getRegisteredAddress(){
		return this.registeredAddress;
	}

	public void setRegisteredAddress(String registeredAddress){
		this.registeredAddress = registeredAddress;
	}
	
	public String getContactPhone(){
		return this.contactPhone;
	}

	public void setContactPhone(String contactPhone){
		this.contactPhone = contactPhone;
	}
	
	public String getCorporateRepresentative(){
		return this.corporateRepresentative;
	}

	public void setCorporateRepresentative(String corporateRepresentative){
		this.corporateRepresentative = corporateRepresentative;
	}
	
	public String getIdNo(){
		return this.idNo;
	}

	public void setIdNo(String idNo){
		this.idNo = idNo;
	}
	
	public String getCorContactPhone(){
		return this.corContactPhone;
	}

	public void setCorContactPhone(String corContactPhone){
		this.corContactPhone = corContactPhone;
	}
	
	public String getName(){
		return this.name;
	}

	public void setName(String name){
		this.name = name;
	}
	
	public String getGroupCode(){
		return this.groupCode;
	}

	public void setGroupCode(String groupCode){
		this.groupCode = groupCode;
	}
	
	public String getDlrCode(){
		return this.dlrCode;
	}

	public void setDlrCode(String dlrCode){
		this.dlrCode = dlrCode;
	}
	
	public String getDistName(){
		return this.distName;
	}

	public void setDistName(String distName){
		this.distName = distName;
	}
	
	public Double getSuretyBalance(){
		return this.suretyBalance;
	}

	public void setSuretyBalance(Double suretyBalance){
		this.suretyBalance = suretyBalance;
	}
}