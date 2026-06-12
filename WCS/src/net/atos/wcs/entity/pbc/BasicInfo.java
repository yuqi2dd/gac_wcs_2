package net.atos.wcs.entity.pbc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 个人基本信息
 */
public class BasicInfo {
    /**
     * 身份信息
     */
    private String custName;//姓名
    private String idType;//证件类型
    private String idNumber;//证件号码
    private String birthday;//出生日期
    private String spouseStatus;//婚姻状态
    private String education;//学历
    private String qualification;//学位
    private String workStatus;//就业状况
    private String nationality;//国籍
    private String email;//电子邮箱
    private String contactAddress;//通信地址
    private String hukouAddress;//户籍地址
    private Map phoneMap = new HashMap();

    /**
     * 配偶信息
     */
    private String spouseName;//姓名
    private String spouseIdType;//证件类型
    private String spouseIdNumber;//证件号码
    private String spouseWorkCompany;//工作单位
    private String spousePhone;//联系电话

    /**
     * 居住信息
     */
    private List<AddressInfo> addressInfoList = new ArrayList<AddressInfo>();

    /**
     * 职业信息
     */
    private List<OccupationInfo> occupationInfoList = new ArrayList<OccupationInfo>();

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getSpouseStatus() {
        return spouseStatus;
    }

    public void setSpouseStatus(String spouseStatus) {
        this.spouseStatus = spouseStatus;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(String workStatus) {
        this.workStatus = workStatus;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactAddress() {
        return contactAddress;
    }

    public void setContactAddress(String contactAddress) {
        this.contactAddress = contactAddress;
    }

    public String getHukouAddress() {
        return hukouAddress;
    }

    public void setHukouAddress(String hukouAddress) {
        this.hukouAddress = hukouAddress;
    }

    public Map getPhoneMap() {
        return phoneMap;
    }

    public void setPhoneMap(Map phoneMap) {
        this.phoneMap = phoneMap;
    }

    public String getSpouseName() {
        return spouseName;
    }

    public void setSpouseName(String spouseName) {
        this.spouseName = spouseName;
    }

    public String getSpouseIdType() {
        return spouseIdType;
    }

    public void setSpouseIdType(String spouseIdType) {
        this.spouseIdType = spouseIdType;
    }

    public String getSpouseIdNumber() {
        return spouseIdNumber;
    }

    public void setSpouseIdNumber(String spouseIdNumber) {
        this.spouseIdNumber = spouseIdNumber;
    }

    public String getSpouseWorkCompany() {
        return spouseWorkCompany;
    }

    public void setSpouseWorkCompany(String spouseWorkCompany) {
        this.spouseWorkCompany = spouseWorkCompany;
    }

    public String getSpousePhone() {
        return spousePhone;
    }

    public void setSpousePhone(String spousePhone) {
        this.spousePhone = spousePhone;
    }

    public List<AddressInfo> getAddressInfoList() {
        return addressInfoList;
    }

    public void setAddressInfoList(List<AddressInfo> addressInfoList) {
        this.addressInfoList = addressInfoList;
    }

    public List<OccupationInfo> getOccupationInfoList() {
        return occupationInfoList;
    }

    public void setOccupationInfoList(List<OccupationInfo> occupationInfoList) {
        this.occupationInfoList = occupationInfoList;
    }
}
