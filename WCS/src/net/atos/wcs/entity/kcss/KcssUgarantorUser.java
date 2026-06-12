package net.atos.wcs.entity.kcss;

import java.io.Serializable;
import java.util.Date;

/**
 * 职责：自然保证人数据库映射对象(WCS_COLLATERAL_PERSONAL_DIM)
 *
 * @author linjl
 *
 */
public class KcssUgarantorUser implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 经销商ID(DLR_ID)
	 */
	private Long dlrId;

	/**
	 * 保证人(自然人)姓名(NAME)
	 */
	private String name;

	/**
	 * 证件号码(ID_NO)
	 */
	private String idNo;

	/**
	 * 出生日期(BIRTHDAY)
	 */
	private String birthday;

	/**
	 * 证件地址(ADDRESS)
	 */
	private String address;

	/**
	 * 联系电话(PHONE)
	 */
	private String phone;
	public KcssUgarantorUser(){
	}

	public Long getDlrId(){
		return this.dlrId;
	}

	public void setDlrId(Long dlrId){
		this.dlrId = dlrId;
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
	
	public String getBirthday(){
		return this.birthday;
	}

	public void setBirthday(String birthday){
		this.birthday = birthday;
	}
	
	public String getAddress(){
		return this.address;
	}

	public void setAddress(String address){
		this.address = address;
	}
	
	public String getPhone(){
		return this.phone;
	}

	public void setPhone(String phone){
		this.phone = phone;
	}
}