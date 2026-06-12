package net.atos.wcs.entity.pbc;

public class PbcRecord {
    //证件类型
    private String idType;
    //报告唯一标识
    private String code;
    //证件号码
    private String idNumber;
    //报告编号
    private String pkId;
    //查得时间
    private String searchDate;
    //查询原因
    private String searchReason;


    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getPkId() {
        return pkId;
    }

    public void setPkId(String pkId) {
        this.pkId = pkId;
    }

    public String getSearchDate() {
        return searchDate;
    }

    public void setSearchDate(String searchDate) {
        this.searchDate = searchDate;
    }

    public String getSearchReason() {
        return searchReason;
    }

    public void setSearchReason(String searchReason) {
        this.searchReason = searchReason;
    }
}
