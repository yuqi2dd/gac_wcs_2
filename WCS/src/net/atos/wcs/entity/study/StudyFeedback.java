package net.atos.wcs.entity.study;

import java.io.Serializable;
import java.util.Date;

/**
 * 职责：学习反馈数据库映射对象
 *
 * @author linjl
 *
 */
public class StudyFeedback implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	private String id;

	/**
	 * 学习资料主键
	 */
	private String siId;

	/**
	 * 学习情况主键
	 */
	private String spId;

	/**
	 * 创建时间
	 */
	private Date createTime;

	/**
	 * 更新时间
	 */
	private Date updateTime;

	/**
	 * 删除时间
	 */
	private Date deleteTime;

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
	public StudyFeedback(){
	}

	public String getId(){
		return this.id;
	}

	public void setId(String id){
		this.id = id;
	}

	public String getSiId(){
		return this.siId;
	}

	public void setSiId(String siId){
		this.siId = siId;
	}

	public String getSpId(){
		return this.spId;
	}

	public void setSpId(String spId){
		this.spId = spId;
	}

	public Date getCreateTime(){
		return this.createTime;
	}

	public void setCreateTime(Date createTime){
		this.createTime = createTime;
	}

	public Date getUpdateTime(){
		return this.updateTime;
	}

	public void setUpdateTime(Date updateTime){
		this.updateTime = updateTime;
	}

	public Date getDeleteTime(){
		return this.deleteTime;
	}

	public void setDeleteTime(Date deleteTime){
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