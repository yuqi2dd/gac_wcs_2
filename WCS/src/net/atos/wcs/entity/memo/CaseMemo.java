package net.atos.wcs.entity.memo;

import java.util.Date;
import java.util.UUID;


/**
 * BdCaseMemo entity. @author MyEclipse Persistence Tools
 */

public class CaseMemo implements java.io.Serializable {

	// Fields

	private String memoId;
	private String caseId;
	private String memoContent;
	private Date createTime;
	private String userId;

	// Constructors

	/** default constructor */
	public CaseMemo() {
		this.memoId = UUID.randomUUID().toString().replaceAll("-", "");
	}

	// Property accessors

	public String getMemoId() {
		return this.memoId;
	}

	public void setMemoId(String memoId) {
		this.memoId = memoId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getMemoContent() {
		return this.memoContent;
	}

	public void setMemoContent(String memoContent) {
		this.memoContent = memoContent;
	}

	

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	

}