package net.atos.wcs.entity.kcss;

/**
 * 职责：经销商附件数据库映射对象
 *
 * @author linjl
 *
 */
public class KcssFiles implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	private String id;

	/**
	 * 经销商ID
	 */
	private String dealerId;

	/**
	 * 创建时间
	 */
	private java.util.Date createTime;

	/**
	 * 更新时间
	 */
	private java.util.Date updateTime;

	/**
	 * 删除时间
	 */
	private java.util.Date deleteTime;

	/**
	 * 逻辑删除
	 */
	private String isDelete;

	/**
	 * 创建人
	 */
	private String createUserName;

	/**
	 * 创建人标识
	 */
	private String createUser;

	/**
	 * 创建岗位
	 */
	private String createPosition;

	/**
	 * 文件名称
	 */
	private String fileTitle;

	/**
	 * 文件类型
	 */
	private String fileType;

	/**
	 * 文件路径
	 */
	private String filePath;

	/**
	 * 文件大小
	 */
	private Integer fileSize;

	/**
	 * 文件后缀
	 */
	private String fileExt;
	public KcssFiles(){
	}

	public String getId(){
		return this.id;
	}

	public void setId(String id){
		this.id = id;
	}

	public String getDealerId(){
		return this.dealerId;
	}

	public void setDealerId(String dealerId){
		this.dealerId = dealerId;
	}

	public java.util.Date getCreateTime(){
		return this.createTime;
	}

	public void setCreateTime(java.util.Date createTime){
		this.createTime = createTime;
	}

	public java.util.Date getUpdateTime(){
		return this.updateTime;
	}

	public void setUpdateTime(java.util.Date updateTime){
		this.updateTime = updateTime;
	}

	public java.util.Date getDeleteTime(){
		return this.deleteTime;
	}

	public void setDeleteTime(java.util.Date deleteTime){
		this.deleteTime = deleteTime;
	}

	public String getIsDelete(){
		return this.isDelete;
	}

	public void setIsDelete(String isDelete){
		this.isDelete = isDelete;
	}

	public String getCreateUserName(){
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName){
		this.createUserName = createUserName;
	}

	public String getCreateUser(){
		return this.createUser;
	}

	public void setCreateUser(String createUser){
		this.createUser = createUser;
	}

	public String getCreatePosition(){
		return this.createPosition;
	}

	public void setCreatePosition(String createPosition){
		this.createPosition = createPosition;
	}

	public String getFileTitle(){
		return this.fileTitle;
	}

	public void setFileTitle(String fileTitle){
		this.fileTitle = fileTitle;
	}

	public String getFileType(){
		return this.fileType;
	}

	public void setFileType(String fileType){
		this.fileType = fileType;
	}

	public String getFilePath(){
		return this.filePath;
	}

	public void setFilePath(String filePath){
		this.filePath = filePath;
	}

	public Integer getFileSize(){
		return this.fileSize;
	}

	public void setFileSize(Integer fileSize){
		this.fileSize = fileSize;
	}

	public String getFileExt(){
		return this.fileExt;
	}

	public void setFileExt(String fileExt){
		this.fileExt = fileExt;
	}
}