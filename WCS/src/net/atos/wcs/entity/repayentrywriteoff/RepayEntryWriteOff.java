package net.atos.wcs.entity.repayentrywriteoff;

import java.util.Date;


/**
 * RepayEntryWriteOff entity. @author MyEclipse Persistence Tools
 */

public class RepayEntryWriteOff  implements java.io.Serializable {


    // Fields    

	private String entryId;			//还款编号
	private String caseId;			//案件编号
	private String contractNo;      // 合同号
	private Double repaymentAmt;	//还款金额
	private String repaymentPnme;	//还款人
	private Date entryTime;			//还款时间
	private String userId;			//录入人
	private String checkUser;		//复核人
	private String entryFlag;		//已入账标识(未复核N，已复核P，已入账Y)
	private Date checkTime;			//复核时间
	private Date repayEntryTime;	//入账时间
	private String remark;			//备注
    private String repaymenttype;	//还款类型（00001现金,00035体外收款）
    private String repaymentaccount;//还款账户(体外收款时用)
    private String positionId;
    private String isSyn;
    private String synMsg;


    // Constructors

    /** default constructor */
    public RepayEntryWriteOff() {
    }

    
    /** full constructor */
    public RepayEntryWriteOff(String caseId, Double repaymentAmt, String repaymentPnme, Date entryTime, String userId, String checkUser, String entryFlag, Date checkTime, Date repayEntryTime, String remark, String repaymenttype, String repaymentaccount) {
        this.caseId = caseId;
        this.repaymentAmt = repaymentAmt;
        this.repaymentPnme = repaymentPnme;
        this.entryTime = entryTime;
        this.userId = userId;
        this.checkUser = checkUser;
        this.entryFlag = entryFlag;
        this.checkTime = checkTime;
        this.repayEntryTime = repayEntryTime;
        this.remark = remark;
        this.repaymenttype = repaymenttype;
        this.repaymentaccount = repaymentaccount;
    }

   
    // Property accessors

    public String getEntryId() {
        return this.entryId;
    }
    
    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public String getCaseId() {
        return this.caseId;
    }
    
    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }
    
    public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	
    public Double getRepaymentAmt() {
        return this.repaymentAmt;
    }
    
    public void setRepaymentAmt(Double repaymentAmt) {
        this.repaymentAmt = repaymentAmt;
    }

    public String getRepaymentPnme() {
        return this.repaymentPnme;
    }
    
    public void setRepaymentPnme(String repaymentPnme) {
        this.repaymentPnme = repaymentPnme;
    }

    public Date getEntryTime() {
        return this.entryTime;
    }
    
    public void setEntryTime(Date entryTime) {
        this.entryTime = entryTime;
    }

    public String getUserId() {
        return this.userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCheckUser() {
        return this.checkUser;
    }
    
    public void setCheckUser(String checkUser) {
        this.checkUser = checkUser;
    }

    public String getEntryFlag() {
        return this.entryFlag;
    }
    
    public void setEntryFlag(String entryFlag) {
        this.entryFlag = entryFlag;
    }

    public Date getCheckTime() {
        return this.checkTime;
    }
    
    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public Date getRepayEntryTime() {
        return this.repayEntryTime;
    }
    
    public void setRepayEntryTime(Date repayEntryTime) {
        this.repayEntryTime = repayEntryTime;
    }

    public String getRemark() {
        return this.remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRepaymenttype() {
        return this.repaymenttype;
    }
    
    public void setRepaymenttype(String repaymenttype) {
        this.repaymenttype = repaymenttype;
    }

    public String getRepaymentaccount() {
        return this.repaymentaccount;
    }
    
    public void setRepaymentaccount(String repaymentaccount) {
        this.repaymentaccount = repaymentaccount;
    }


	public String getPositionId() {
		return positionId;
	}


	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

    public String getIsSyn() {
        return isSyn;
    }

    public void setIsSyn(String isSyn) {
        this.isSyn = isSyn;
    }

    public String getSynMsg() {
        return synMsg;
    }

    public void setSynMsg(String synMsg) {
        this.synMsg = synMsg;
    }
}