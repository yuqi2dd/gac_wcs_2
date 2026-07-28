package com.worldline.wcs.web.system.smsrecord.dto;

/**
 * 短信日志记录查询条件。
 * 对应旧 JSP 表单字段：contractNo / bpFullname / phoneNo，均为可空模糊匹配。
 */
public class SmsRecordFilterDto {

    /** 合同号，对应 CM_CASE_SUM.CONTRACT_NO */
    private String contractNo;

    /** 接收人名称，对应 BD_CHANNEL_RECORD.BP_FULLNAME */
    private String bpFullname;

    /** 手机号，对应 BD_CHANNEL_RECORD.SMS_PHONE */
    private String phoneNo;

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getBpFullname() {
        return bpFullname;
    }

    public void setBpFullname(String bpFullname) {
        this.bpFullname = bpFullname;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }
}
