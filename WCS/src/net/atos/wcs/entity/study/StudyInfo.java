package net.atos.wcs.entity.study;

import java.io.Serializable;
import java.util.Date;

/**
 * 职责：合规文件数据库映射对象
 *
 * @author linjl
 *
 */
public class StudyInfo implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	private String id;

	/**
	 * 文件名称
	 */
	private String fileTitle;

	/**
	 * 学习时长
	 */
	private Integer studyTime;

	/**
	 * 是否强制学习
	 */
	private String isStudy;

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

	/**
	 * 更新人
	 */
	private String updateUserName;

	/**
	 * 更新人标识
	 */
	private String updateUser;

	/**
	 * 创建人
	 */
	private String createUserName;

	/**
	 * 创建人标识
	 */
	private String createUser;

	/**
	 * 文件上传时间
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
	 * 创建岗位标识
	 */
	private String createPosition;

	/**
	 * 逻辑删除
	 */
	private String isDelete;

	/**
	 * 权限
	 */
	private Integer fileAuth;

	/**
	 * 是否反馈
	 */
	private String isFeedback;
	public StudyInfo(){
	}

	public String getId(){
		return this.id;
	}

	public void setId(String id){
		this.id = id;
	}

	public String getFileTitle(){
		return this.fileTitle;
	}

	public void setFileTitle(String fileTitle){
		this.fileTitle = fileTitle;
	}

	public Integer getStudyTime(){
		return this.studyTime;
	}

	public void setStudyTime(Integer studyTime){
		this.studyTime = studyTime;
	}

	public String getIsStudy(){
		return this.isStudy;
	}

	public void setIsStudy(String isStudy){
		this.isStudy = isStudy;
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

	public String getUpdateUserName(){
		return this.updateUserName;
	}

	public void setUpdateUserName(String updateUserName){
		this.updateUserName = updateUserName;
	}

	public String getUpdateUser(){
		return this.updateUser;
	}

	public void setUpdateUser(String updateUser){
		this.updateUser = updateUser;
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

	public String getCreatePosition(){
		return this.createPosition;
	}

	public void setCreatePosition(String createPosition){
		this.createPosition = createPosition;
	}

	public String getIsDelete(){
		return this.isDelete;
	}

	public void setIsDelete(String isDelete){
		this.isDelete = isDelete;
	}

	public Integer getFileAuth(){
		return this.fileAuth;
	}

	public void setFileAuth(Integer fileAuth){
		this.fileAuth = fileAuth;
	}

	public String getIsFeedback(){
		return this.isFeedback;
	}

	public void setIsFeedback(String isFeedback){
		this.isFeedback = isFeedback;
	}
}