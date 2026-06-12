package net.atos.wcs.entity.kcss;

/**
 * 职责：经销商品牌数据库映射对象 (WCS_DEALER_BRAND_DIM)
 *
 * @author linjl
 *
 */
public class KcssDealerBrand implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 经销商名称 (DLR_NAME)
	 */
	private String dlrName;
	
	/**
	 * 经销商唯一 ID(DLR_ID)
	 */
	private Long dlrId;
	
	/**
	 * 经销商代码 (DLR_CODE)
	 */
	private String dlrCode;
	
	/**
	 * 最近一次激活时间 (LATEST_ACTIVE_DATE)
	 */
	private java.util.Date latestActiveDate;
	


	public KcssDealerBrand(){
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
	
	public String getDlrCode(){
		return this.dlrCode;
	}

	public void setDlrCode(String dlrCode){
		this.dlrCode = dlrCode;
	}
	
	public java.util.Date getLatestActiveDate(){
		return this.latestActiveDate;
	}

	public void setLatestActiveDate(java.util.Date latestActiveDate){
		this.latestActiveDate = latestActiveDate;
	}
	

}
