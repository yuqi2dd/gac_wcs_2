package net.atos.wcs.entity.telnbrmemo;

import java.util.Date;

/**
 * TelnbrMemo entity - 电话号码备注
 * BD_TELNBR_MEMO 表实体（使用复合主键）
 */
public class TelnbrMemo implements java.io.Serializable {

	// 复合主键
	private TelnbrMemoId id;
	private String memo;
	private String updateUser;
	private Date updateTime;

	// Constructors

	/** default constructor */
	public TelnbrMemo() {
	}

	/** minimal constructor */
	public TelnbrMemo(TelnbrMemoId id) {
		this.id = id;
	}

	/** full constructor */
	public TelnbrMemo(TelnbrMemoId id, String memo, String updateUser, Date updateTime) {
		this.id = id;
		this.memo = memo;
		this.updateUser = updateUser;
		this.updateTime = updateTime;
	}

	// Property accessors

	public TelnbrMemoId getId() {
		return this.id;
	}

	public void setId(TelnbrMemoId id) {
		this.id = id;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getUpdateUser() {
		return this.updateUser;
	}

	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}

	public Date getUpdateTime() {
		return this.updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}
}

