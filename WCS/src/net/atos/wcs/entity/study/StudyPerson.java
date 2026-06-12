package net.atos.wcs.entity.study;

import java.io.Serializable;
import java.util.Date;

/**
 * 职责：学习情况数据库映射对象
 *
 * @author linjl
 *
 */
public class StudyPerson implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	private String id;

	/**
	 * 学习主键
	 */
	private String siId;

	/**
	 * 创建时间
	 */
	private Date createTime;

	/**
	 * 更新时间
	 */
	private Date updateTime;

	/**
	 * 创建岗位
	 */
	private String createPosition;

	/**
	 * 用户名称
	 */
	private String userName;

	/**
	 * 用户标识
	 */
	private String userId;

	/**
	 * 状态
	 */
	private Integer openStatus;

	/**
	 * 逻辑删除
	 */
	private String isDelete;

	/**
	 * 删除时间
	 */
	private Date deleteTime;

	/**
	 * 学习/查看时间
	 */
	private Date openTime;

	/**
	 * IP地址
	 */
	private String userIp;
	public StudyPerson(){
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

	public String getCreatePosition(){
		return this.createPosition;
	}

	public void setCreatePosition(String createPosition){
		this.createPosition = createPosition;
	}

	public String getUserName(){
		return this.userName;
	}

	public void setUserName(String userName){
		this.userName = userName;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public Integer getOpenStatus(){
		return this.openStatus;
	}

	public void setOpenStatus(Integer openStatus){
		this.openStatus = openStatus;
	}

	public String getIsDelete(){
		return this.isDelete;
	}

	public void setIsDelete(String isDelete){
		this.isDelete = isDelete;
	}

	public Date getDeleteTime(){
		return this.deleteTime;
	}

	public void setDeleteTime(Date deleteTime){
		this.deleteTime = deleteTime;
	}

	public Date getOpenTime(){
		return this.openTime;
	}

	public void setOpenTime(Date openTime){
		this.openTime = openTime;
	}

	public String getUserIp(){
		return this.userIp;
	}

	public void setUserIp(String userIp){
		this.userIp = userIp;
	}
}