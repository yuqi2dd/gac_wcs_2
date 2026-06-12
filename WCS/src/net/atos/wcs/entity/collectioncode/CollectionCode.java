package net.atos.wcs.entity.collectioncode;

import java.sql.Timestamp;
import java.util.Locale;

import org.springframework.context.i18n.LocaleContextHolder;

public class CollectionCode {

	private String collectionCodeId;
	private String collectionCodeName;
	private String collectionCodeComment;
	private Integer score = 1;
	private String isContactable = "Y";
	private String isEffectable;
	private String isPtpAmount;
	private String isStatble = "Y";
	private String timeUnit = "d";
	private String modifyUser;
	private Timestamp modifyDatetime;
	private String collectionCodeNameEn;
	private String collectionCodeCommentEn;
	private Integer appointmentDay;

	private String blPhoneColl;//电话催收
	private String blFieldColl;//实地催收
	private String blOutsrColl;//外包
	private String blLitigColl;//诉讼
	private String blPreWrtoff;//待核销
	private String blOtherBowl;//其他
	private String blRepossCol;//车辆处置
	private String blInfRepair;//信息修复

	//private Integer appointDays;
	//private Integer appointHours;	
	//private Integer appointMinute;   //约会分钟数

	
	public String getCollectionCodeId() {
		return collectionCodeId;
	}
	public void setCollectionCodeId(String collectionCodeId) {
		this.collectionCodeId = collectionCodeId;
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
	public Integer getScore() {
		return score;
	}
	public void setScore(Integer score) {
		this.score = score;
	}
	public String getIsContactable() {
		return isContactable;
	}
	public void setIsContactable(String isContactable) {
		this.isContactable = isContactable;
	}
	public String getIsEffectable() {
		return isEffectable;
	}
	public void setIsEffectable(String isEffectable) {
		this.isEffectable = isEffectable;
	}
	public String getIsPtpAmount() {
		return isPtpAmount;
	}
	public void setIsPtpAmount(String isPtpAmount) {
		this.isPtpAmount = isPtpAmount;
	}
	public String getIsStatble() {
		return isStatble;
	}
	public void setIsStatble(String isStatble) {
		this.isStatble = isStatble;
	}
	public String getTimeUnit() {
		return timeUnit;
	}
	public void setTimeUnit(String timeUnit) {
		this.timeUnit = timeUnit;
	}
	public String getModifyUser() {
		return modifyUser;
	}
	public void setModifyUser(String modifyUser) {
		this.modifyUser = modifyUser;
	}
	public Timestamp getModifyDatetime() {
		return modifyDatetime;
	}
	public void setModifyDatetime(Timestamp modifyDatetime) {
		this.modifyDatetime = modifyDatetime;
	}
	public String getCollectionCodeNameEn() {
		return collectionCodeNameEn;
	}
	public void setCollectionCodeNameEn(String collectionCodeNameEn) {
		this.collectionCodeNameEn = collectionCodeNameEn;
	}
	public String getCollectionCodeCommentEn() {
		return collectionCodeCommentEn;
	}
	public void setCollectionCodeCommentEn(String collectionCodeCommentEn) {
		this.collectionCodeCommentEn = collectionCodeCommentEn;
	}
	
	public String getCollectionCodeNameI18N() {
		Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale))
			return getCollectionCodeNameEn();
		return getCollectionCodeName();
	}
	public String getCollectionCodeCommentI18N() {
		Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale))
			return getCollectionCodeCommentEn();
		return getCollectionCodeComment();
	}
	public Integer getAppointmentDay() {
		return appointmentDay;
	}
	public void setAppointmentDay(Integer appointmentDay) {
		this.appointmentDay = appointmentDay;
	}

	public String getBlPhoneColl() {
		return blPhoneColl;
	}

	public void setBlPhoneColl(String blPhoneColl) {
		this.blPhoneColl = blPhoneColl;
	}

	public String getBlFieldColl() {
		return blFieldColl;
	}

	public void setBlFieldColl(String blFieldColl) {
		this.blFieldColl = blFieldColl;
	}

	public String getBlOutsrColl() {
		return blOutsrColl;
	}

	public void setBlOutsrColl(String blOutsrColl) {
		this.blOutsrColl = blOutsrColl;
	}

	public String getBlLitigColl() {
		return blLitigColl;
	}

	public void setBlLitigColl(String blLitigColl) {
		this.blLitigColl = blLitigColl;
	}

	public String getBlPreWrtoff() {
		return blPreWrtoff;
	}

	public void setBlPreWrtoff(String blPreWrtoff) {
		this.blPreWrtoff = blPreWrtoff;
	}

	public String getBlOtherBowl() {
		return blOtherBowl;
	}

	public void setBlOtherBowl(String blOtherBowl) {
		this.blOtherBowl = blOtherBowl;
	}

	public String getBlRepossCol() {
		return blRepossCol;
	}

	public void setBlRepossCol(String blRepossCol) {
		this.blRepossCol = blRepossCol;
	}

	public String getBlInfRepair() {
		return blInfRepair;
	}

	public void setBlInfRepair(String blInfRepair) {
		this.blInfRepair = blInfRepair;
	}
}
