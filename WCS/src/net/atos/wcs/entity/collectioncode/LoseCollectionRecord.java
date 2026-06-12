package net.atos.wcs.entity.collectioncode;

import java.sql.Timestamp;
import java.util.Locale;

import org.springframework.context.i18n.LocaleContextHolder;

public class LoseCollectionRecord {

	private String collectionId;
	private String caseId;
	private String collectionCodeName;
	private String collectionCodeComment;
	private String collectionUser;
	private Timestamp createDatetime;
	private String lostContactFlag;
	public String getCollectionId() {
		return collectionId;
	}
	public void setCollectionId(String collectionId) {
		this.collectionId = collectionId;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getCollectionCodeName() {
		return collectionCodeName;
	}
	public void setCollectionCodeName(String collectionCodeName) {
		this.collectionCodeName = collectionCodeName;
	}
	public String getCollectionCodeComment() {
		return collectionCodeComment;
	}
	public void setCollectionCodeComment(String collectionCodeComment) {
		this.collectionCodeComment = collectionCodeComment;
	}
	public String getCollectionUser() {
		return collectionUser;
	}
	public void setCollectionUser(String collectionUser) {
		this.collectionUser = collectionUser;
	}
	public Timestamp getCreateDatetime() {
		return createDatetime;
	}
	public void setCreateDatetime(Timestamp createDatetime) {
		this.createDatetime = createDatetime;
	}
	public String getLostContactFlag() {
		return lostContactFlag;
	}
	public void setLostContactFlag(String lostContactFlag) {
		this.lostContactFlag = lostContactFlag;
	}
	
}
