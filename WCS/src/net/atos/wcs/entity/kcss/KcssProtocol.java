package net.atos.wcs.entity.kcss;

/**
 * 职责：协议编号数据库映射对象 (WCS_PROTOCOL_DIM)
 *
 * @author linjl
 *
 */
public class KcssProtocol implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 协议编号 (PROTOCOL_CODE)
	 */
	private String protocolCode;
	
	/**
	 * 经销商名称 (DLR_NAME)
	 */
	private String dlrName;
	
	/**
	 * 经销商唯一 ID(DLR_ID)
	 */
	private Long dlrId;
	
	/**
	 * 协议签订时间 (SIGN_COMPLETE_DATE)
	 */
	private java.util.Date signCompleteDate;
	


	public KcssProtocol(){
	}

	public String getProtocolCode(){
		return this.protocolCode;
	}

	public void setProtocolCode(String protocolCode){
		this.protocolCode = protocolCode;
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
	
	public java.util.Date getSignCompleteDate(){
		return this.signCompleteDate;
	}

	public void setSignCompleteDate(java.util.Date signCompleteDate){
		this.signCompleteDate = signCompleteDate;
	}
	

}
