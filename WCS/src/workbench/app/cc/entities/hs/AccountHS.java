package workbench.app.cc.entities.hs;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class AccountHS implements java.io.Serializable {

	private static final long serialVersionUID = -7265342079591002564L;

	private String acctEntityId;

	/* 主机文件字段 */
	private String updflag;
	private String acctbank;
	private String acctbrch;
	private String acctnbr;
	private String acctcust;
	private String acctcorcus;
	private String acctblk;
	private Date acctblkdte;
	private String acctstat;
	private String acctpdt;
	private Date acctdtopen;
	private String acctdlttyp;
	private BigDecimal acctcrlmt;
	private BigDecimal acctavcr;
	private BigDecimal acctchlmt;
	private BigDecimal acctavcash;
	private BigDecimal acctoutbal;
	private BigDecimal acctamtoau;
	private BigDecimal acctcurblc;
	private BigDecimal acctcsaoau; // @CITIC
	private BigDecimal acctcurblr;
	private Date acctdtcrl;
	private Date acctdtlcrl;
	private Date acctdtlsmt;
	private Date acctdtdued;
	private BigDecimal acctsmtblc;
	private BigDecimal accttatdue;
	private BigDecimal acctolaccr;
	private BigDecimal acctolamt;
	private BigDecimal acctupamt;
	private BigDecimal acctlpmta;
	private Date acctdtlpmt;
	private Date acctdtldlq;
	private BigDecimal acctamtlad;
	private Date acctdtladv;
	private BigDecimal acctamtlpu;
	private Date acctdtlpur;
	private BigDecimal acctchgoc;
	private BigDecimal acctchgor;
	private Date acctdtpdlq;
	private String acctcycdue;
	private BigDecimal acctpastd;
	private BigDecimal acct30day;
	private BigDecimal acct60day;
	private BigDecimal acct90day;
	private BigDecimal acct120day;
	private BigDecimal acct150day;
	private BigDecimal acct180day;
	private BigDecimal acct210day;
	private Integer acctpdcnt;
	private Integer acct030cnt;
	private Integer acct060cnt;
	private Integer acct090cnt;
	private Integer acct120cnt;
	private Integer acct150cnt;
	private Integer acct180cnt;
	private Integer acct210cnt;
	private String acct24sts;
	private Date acctdtlage;
	private String acctrsncde;
	private BigDecimal acctdspamt;
	private Date acctdtwrto;
	private String acctddpmt;
	private String acctsmtbil; // @CITIC
	private String acctddbank; // @CITIC
	private String acctddacc;
	private BigDecimal bilrtlamt; // @CITIC
	private BigDecimal bilcshamt; // @CITIC
	private BigDecimal intrtlamt; // @CITIC
	private BigDecimal intcshamt; // @CITIC
	private String cardnbr; // @CITIC
	private Integer dlqdate; // @CITIC
	private String acctestmti; // @CITIC
	private String acctsmsi;// @CITIC
	private String acctstdaln; // @CITIC
	private Integer acctStmtCyc; // @CITIC
	private BigDecimal currDue; //@CITIC
	private String acctcurr;
	private BigDecimal acctcracc; //@CITIC

	/* 中信忽略字段 不再使用 */
	// private BigDecimal accttbal1;
	// private BigDecimal acctann;
	// private BigDecimal acctdeq;
	// private BigDecimal acctsvc;
	// private BigDecimal acctint1;
	// private BigDecimal acctoth;

	/* 催收系统自定义字段 */

	private int recordNumber;
	private Date createDate;
	private Date satisfyDate;
	private Timestamp updflagDate;
	private BigDecimal tatBilAmt; // @CITIC
	private Date lastRcDate; // @CITIC
	private String lastRcCycDue; // @CITIC
	private BigDecimal lastRcAmount; // @CITIC
	private String crdnbr;
	private String productCode; // @CITIC
	private String caseId;
	private String smallAmtFlag; // @CITIC
	private Integer acctDlqDays;

	private CardHS cardHS;
	private CaseSumHS caseSumHS;
	private Set transactionsHS = new HashSet(0);

	/* 不再进行维护的自定义字段 */

	private BigDecimal acctupamtOri;
	private BigDecimal acctupamtLst;
	private BigDecimal lstActionTatdue;
	private BigDecimal lstActionCurBal;
	private String ccFlagId;
	private Date ccFlagDate;

	public AccountHS() {
	}

	public String getAcctEntityId() {
		return this.acctEntityId;
	}

	public void setAcctEntityId(String acctEntityId) {
		this.acctEntityId = acctEntityId;
	}

	public String getUpdflag() {
		return this.updflag;
	}

	public void setUpdflag(String updflag) {
		this.updflag = updflag;
	}

	public Timestamp getUpdflagDate() {
		return this.updflagDate;
	}

	public void setUpdflagDate(Timestamp updflagDate) {
		this.updflagDate = updflagDate;
	}

	public String getAcctbank() {
		return this.acctbank;
	}

	public void setAcctbank(String acctbank) {
		this.acctbank = acctbank;
	}

	public String getAcctbrch() {
		return this.acctbrch;
	}

	public void setAcctbrch(String acctbrch) {
		this.acctbrch = acctbrch;
	}

	public String getAcctnbr() {
		return this.acctnbr;
	}

	public void setAcctnbr(String acctnbr) {
		this.acctnbr = acctnbr;
	}

	public String getAcctcust() {
		return this.acctcust;
	}

	public void setAcctcust(String acctcust) {
		this.acctcust = acctcust;
	}

	public String getAcctcorcus() {
		return this.acctcorcus;
	}

	public void setAcctcorcus(String acctcorcus) {
		this.acctcorcus = acctcorcus;
	}

	public String getAcctblk() {
		return this.acctblk;
	}

	public void setAcctblk(String acctblk) {
		this.acctblk = acctblk;
	}

	public Date getAcctblkdte() {
		return this.acctblkdte;
	}

	public void setAcctblkdte(Date acctblkdte) {
		this.acctblkdte = acctblkdte;
	}

	public String getAcctstat() {
		return this.acctstat;
	}

	public void setAcctstat(String acctstat) {
		this.acctstat = acctstat;
	}

	public String getAcctpdt() {
		return this.acctpdt;
	}

	public void setAcctpdt(String acctpdt) {
		this.acctpdt = acctpdt;
	}

	public Date getAcctdtopen() {
		return this.acctdtopen;
	}

	public void setAcctdtopen(Date acctdtopen) {
		this.acctdtopen = acctdtopen;
	}

	public String getAcctdlttyp() {
		return this.acctdlttyp;
	}

	public void setAcctdlttyp(String acctdlttyp) {
		this.acctdlttyp = acctdlttyp;
	}

	public BigDecimal getAcctcrlmt() {
		return this.acctcrlmt;
	}

	public void setAcctcrlmt(BigDecimal acctcrlmt) {
		this.acctcrlmt = acctcrlmt;
	}

	public BigDecimal getAcctoutbal() {
		return this.acctoutbal;
	}

	public void setAcctoutbal(BigDecimal acctoutbal) {
		this.acctoutbal = acctoutbal;
	}

	public BigDecimal getAcctamtoau() {
		return this.acctamtoau;
	}

	public void setAcctamtoau(BigDecimal acctamtoau) {
		this.acctamtoau = acctamtoau;
	}

	public BigDecimal getAcctavcr() {
		return this.acctavcr;
	}

	public void setAcctavcr(BigDecimal acctavcr) {
		this.acctavcr = acctavcr;
	}

	public BigDecimal getAcctchlmt() {
		return this.acctchlmt;
	}

	public void setAcctchlmt(BigDecimal acctchlmt) {
		this.acctchlmt = acctchlmt;
	}

	public BigDecimal getAcctavcash() {
		return this.acctavcash;
	}

	public void setAcctavcash(BigDecimal acctavcash) {
		this.acctavcash = acctavcash;
	}

	public BigDecimal getAcctcurblc() {
		return this.acctcurblc;
	}

	public void setAcctcurblc(BigDecimal acctcurblc) {
		this.acctcurblc = acctcurblc;
	}

	public BigDecimal getAcctcurblr() {
		return this.acctcurblr;
	}

	public void setAcctcurblr(BigDecimal acctcurblr) {
		this.acctcurblr = acctcurblr;
	}

	public Date getAcctdtcrl() {
		return this.acctdtcrl;
	}

	public void setAcctdtcrl(Date acctdtcrl) {
		this.acctdtcrl = acctdtcrl;
	}

	public Date getAcctdtlcrl() {
		return this.acctdtlcrl;
	}

	public void setAcctdtlcrl(Date acctdtlcrl) {
		this.acctdtlcrl = acctdtlcrl;
	}

	public Date getAcctdtlsmt() {
		return this.acctdtlsmt;
	}

	public void setAcctdtlsmt(Date acctdtlsmt) {
		this.acctdtlsmt = acctdtlsmt;
	}

	public Date getAcctdtdued() {
		return this.acctdtdued;
	}

	public void setAcctdtdued(Date acctdtdued) {
		this.acctdtdued = acctdtdued;
	}

	public BigDecimal getAcctsmtblc() {
		return this.acctsmtblc;
	}

	public void setAcctsmtblc(BigDecimal acctsmtblc) {
		this.acctsmtblc = acctsmtblc;
	}

	public BigDecimal getAccttatdue() {
		return this.accttatdue;
	}

	public void setAccttatdue(BigDecimal accttatdue) {
		this.accttatdue = accttatdue;
	}

	public String getAcctddpmt() {
		return this.acctddpmt;
	}

	public void setAcctddpmt(String acctddpmt) {
		this.acctddpmt = acctddpmt;
	}

	public String getAcctddacc() {
		return this.acctddacc;
	}

	public void setAcctddacc(String acctddacc) {
		this.acctddacc = acctddacc;
	}

	public BigDecimal getAcctolaccr() {
		return this.acctolaccr;
	}

	public void setAcctolaccr(BigDecimal acctolaccr) {
		this.acctolaccr = acctolaccr;
	}

	public BigDecimal getAcctolamt() {
		return this.acctolamt;
	}

	public void setAcctolamt(BigDecimal acctolamt) {
		this.acctolamt = acctolamt;
	}

	public BigDecimal getAcctupamt() {
		return this.acctupamt;
	}

	public void setAcctupamt(BigDecimal acctupamt) {
		this.acctupamt = acctupamt;
	}

	public BigDecimal getAcctlpmta() {
		return this.acctlpmta;
	}

	public void setAcctlpmta(BigDecimal acctlpmta) {
		this.acctlpmta = acctlpmta;
	}

	public Date getAcctdtlpmt() {
		return this.acctdtlpmt;
	}

	public void setAcctdtlpmt(Date acctdtlpmt) {
		this.acctdtlpmt = acctdtlpmt;
	}

	public Date getAcctdtldlq() {
		return this.acctdtldlq;
	}

	public void setAcctdtldlq(Date acctdtldlq) {
		this.acctdtldlq = acctdtldlq;
	}

	public BigDecimal getAcctamtlad() {
		return this.acctamtlad;
	}

	public void setAcctamtlad(BigDecimal acctamtlad) {
		this.acctamtlad = acctamtlad;
	}

	public Date getAcctdtladv() {
		return this.acctdtladv;
	}

	public void setAcctdtladv(Date acctdtladv) {
		this.acctdtladv = acctdtladv;
	}

	public BigDecimal getAcctamtlpu() {
		return this.acctamtlpu;
	}

	public void setAcctamtlpu(BigDecimal acctamtlpu) {
		this.acctamtlpu = acctamtlpu;
	}

	public Date getAcctdtlpur() {
		return this.acctdtlpur;
	}

	public void setAcctdtlpur(Date acctdtlpur) {
		this.acctdtlpur = acctdtlpur;
	}

	public BigDecimal getAcctchgoc() {
		return this.acctchgoc;
	}

	public void setAcctchgoc(BigDecimal acctchgoc) {
		this.acctchgoc = acctchgoc;
	}

	public BigDecimal getAcctchgor() {
		return this.acctchgor;
	}

	public void setAcctchgor(BigDecimal acctchgor) {
		this.acctchgor = acctchgor;
	}

	public Date getAcctdtpdlq() {
		return this.acctdtpdlq;
	}

	public void setAcctdtpdlq(Date acctdtpdlq) {
		this.acctdtpdlq = acctdtpdlq;
	}

	public String getAcctcycdue() {
		return this.acctcycdue;
	}

	public void setAcctcycdue(String acctcycdue) {
		this.acctcycdue = acctcycdue;
	}

	public BigDecimal getAcctpastd() {
		return this.acctpastd;
	}

	public void setAcctpastd(BigDecimal acctpastd) {
		this.acctpastd = acctpastd;
	}

	public BigDecimal getAcct30day() {
		return this.acct30day;
	}

	public void setAcct30day(BigDecimal acct30day) {
		this.acct30day = acct30day;
	}

	public BigDecimal getAcct60day() {
		return this.acct60day;
	}

	public void setAcct60day(BigDecimal acct60day) {
		this.acct60day = acct60day;
	}

	public BigDecimal getAcct90day() {
		return this.acct90day;
	}

	public void setAcct90day(BigDecimal acct90day) {
		this.acct90day = acct90day;
	}

	public BigDecimal getAcct120day() {
		return this.acct120day;
	}

	public void setAcct120day(BigDecimal acct120day) {
		this.acct120day = acct120day;
	}

	public BigDecimal getAcct150day() {
		return this.acct150day;
	}

	public void setAcct150day(BigDecimal acct150day) {
		this.acct150day = acct150day;
	}

	public BigDecimal getAcct180day() {
		return this.acct180day;
	}

	public void setAcct180day(BigDecimal acct180day) {
		this.acct180day = acct180day;
	}

	public BigDecimal getAcct210day() {
		return this.acct210day;
	}

	public void setAcct210day(BigDecimal acct210day) {
		this.acct210day = acct210day;
	}

	public Integer getAcctpdcnt() {
		return this.acctpdcnt;
	}

	public void setAcctpdcnt(Integer acctpdcnt) {
		this.acctpdcnt = acctpdcnt;
	}

	public Integer getAcct030cnt() {
		return this.acct030cnt;
	}

	public void setAcct030cnt(Integer acct030cnt) {
		this.acct030cnt = acct030cnt;
	}

	public Integer getAcct060cnt() {
		return this.acct060cnt;
	}

	public void setAcct060cnt(Integer acct060cnt) {
		this.acct060cnt = acct060cnt;
	}

	public Integer getAcct090cnt() {
		return this.acct090cnt;
	}

	public void setAcct090cnt(Integer acct090cnt) {
		this.acct090cnt = acct090cnt;
	}

	public Integer getAcct120cnt() {
		return this.acct120cnt;
	}

	public void setAcct120cnt(Integer acct120cnt) {
		this.acct120cnt = acct120cnt;
	}

	public Integer getAcct150cnt() {
		return this.acct150cnt;
	}

	public void setAcct150cnt(Integer acct150cnt) {
		this.acct150cnt = acct150cnt;
	}

	public Integer getAcct180cnt() {
		return this.acct180cnt;
	}

	public void setAcct180cnt(Integer acct180cnt) {
		this.acct180cnt = acct180cnt;
	}

	public Integer getAcct210cnt() {
		return this.acct210cnt;
	}

	public void setAcct210cnt(Integer acct210cnt) {
		this.acct210cnt = acct210cnt;
	}

	public String getAcct24sts() {
		return this.acct24sts;
	}

	public void setAcct24sts(String acct24sts) {
		this.acct24sts = acct24sts;
	}

	public Date getAcctdtlage() {
		return this.acctdtlage;
	}

	public void setAcctdtlage(Date acctdtlage) {
		this.acctdtlage = acctdtlage;
	}

	public String getAcctrsncde() {
		return this.acctrsncde;
	}

	public void setAcctrsncde(String acctrsncde) {
		this.acctrsncde = acctrsncde;
	}

	public String getAcctcurr() {
		return this.acctcurr;
	}

	public void setAcctcurr(String acctcurr) {
		this.acctcurr = acctcurr;
	}

	public BigDecimal getAcctdspamt() {
		return this.acctdspamt;
	}

	public void setAcctdspamt(BigDecimal acctdspamt) {
		this.acctdspamt = acctdspamt;
	}

	public Date getAcctdtwrto() {
		return this.acctdtwrto;
	}

	public void setAcctdtwrto(Date acctdtwrto) {
		this.acctdtwrto = acctdtwrto;
	}

	public BigDecimal getAcctupamtOri() {
		return this.acctupamtOri;
	}

	public void setAcctupamtOri(BigDecimal acctupamtOri) {
		this.acctupamtOri = acctupamtOri;
	}

	public BigDecimal getAcctupamtLst() {
		return this.acctupamtLst;
	}

	public void setAcctupamtLst(BigDecimal acctupamtLst) {
		this.acctupamtLst = acctupamtLst;
	}

	public Integer getAcctDlqDays() {
		return this.acctDlqDays;
	}

	public void setAcctDlqDays(Integer acctDlqDays) {
		this.acctDlqDays = acctDlqDays;
	}

	public Date getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getSatisfyDate() {
		return this.satisfyDate;
	}

	public void setSatisfyDate(Date satisfyDate) {
		this.satisfyDate = satisfyDate;
	}

	public BigDecimal getLstActionTatdue() {
		return this.lstActionTatdue;
	}

	public void setLstActionTatdue(BigDecimal lstActionTatdue) {
		this.lstActionTatdue = lstActionTatdue;
	}

	public BigDecimal getLstActionCurBal() {
		return this.lstActionCurBal;
	}

	public void setLstActionCurBal(BigDecimal lstActionCurBal) {
		this.lstActionCurBal = lstActionCurBal;
	}

	public CardHS getCardHS() {
		return cardHS;
	}

	public void setCardHS(CardHS cardHS) {
		this.cardHS = cardHS;
	}

	public CaseSumHS getCaseSumHS() {
		return caseSumHS;
	}

	public void setCaseSumHS(CaseSumHS caseSumHS) {
		this.caseSumHS = caseSumHS;
	}

	public Set getTransactionsHS() {
		return transactionsHS;
	}

	public void setTransactionsHS(Set transactionsHS) {
		this.transactionsHS = transactionsHS;
	}

	public String getCrdnbr() {
		return crdnbr;
	}

	public void setCrdnbr(String crdnbr) {
		this.crdnbr = crdnbr;
	}

	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Date getCcFlagDate() {
		return ccFlagDate;
	}

	public void setCcFlagDate(Date ccFlagDate) {
		this.ccFlagDate = ccFlagDate;
	}

	public String getCcFlagId() {
		return ccFlagId;
	}

	public void setCcFlagId(String ccFlagId) {
		this.ccFlagId = ccFlagId;
	}

	public BigDecimal getAcctcsaoau() {
		return acctcsaoau;
	}

	public void setAcctcsaoau(BigDecimal acctcsaoau) {
		this.acctcsaoau = acctcsaoau;
	}

	public String getAcctsmtbil() {
		return acctsmtbil;
	}

	public void setAcctsmtbil(String acctsmtbil) {
		this.acctsmtbil = acctsmtbil;
	}

	public String getAcctddbank() {
		return acctddbank;
	}

	public void setAcctddbank(String acctddbank) {
		this.acctddbank = acctddbank;
	}

	public BigDecimal getBilrtlamt() {
		return bilrtlamt;
	}

	public void setBilrtlamt(BigDecimal bilrtlamt) {
		this.bilrtlamt = bilrtlamt;
	}

	public BigDecimal getBilcshamt() {
		return bilcshamt;
	}

	public void setBilcshamt(BigDecimal bilcshamt) {
		this.bilcshamt = bilcshamt;
	}

	public BigDecimal getIntrtlamt() {
		return intrtlamt;
	}

	public void setIntrtlamt(BigDecimal intrtlamt) {
		this.intrtlamt = intrtlamt;
	}

	public BigDecimal getIntcshamt() {
		return intcshamt;
	}

	public void setIntcshamt(BigDecimal intcshamt) {
		this.intcshamt = intcshamt;
	}

	public String getCardnbr() {
		return cardnbr;
	}

	public void setCardnbr(String cardnbr) {
		this.cardnbr = cardnbr;
	}

	public Integer getDlqdate() {
		return dlqdate;
	}

	public void setDlqdate(Integer dlqdate) {
		this.dlqdate = dlqdate;
	}

	public String getAcctestmti() {
		return acctestmti;
	}

	public void setAcctestmti(String acctestmti) {
		this.acctestmti = acctestmti;
	}

	public String getAcctsmsi() {
		return acctsmsi;
	}

	public void setAcctsmsi(String acctsmsi) {
		this.acctsmsi = acctsmsi;
	}

	public String getAcctstdaln() {
		return acctstdaln;
	}

	public void setAcctstdaln(String acctstdaln) {
		this.acctstdaln = acctstdaln;
	}

	public Integer getAcctStmtCyc() {
		return acctStmtCyc;
	}

	public void setAcctStmtCyc(Integer acctStmtCyc) {
		this.acctStmtCyc = acctStmtCyc;
	}

	public String getSmallAmtFlag() {
		return smallAmtFlag;
	}

	public void setSmallAmtFlag(String smallAmtFlag) {
		this.smallAmtFlag = smallAmtFlag;
	}

	public Date getLastRcDate() {
		return lastRcDate;
	}

	public void setLastRcDate(Date lastRcDate) {
		this.lastRcDate = lastRcDate;
	}

	public BigDecimal getLastRcAmount() {
		return lastRcAmount;
	}

	public void setLastRcAmount(BigDecimal lastRcAmount) {
		this.lastRcAmount = lastRcAmount;
	}

	public BigDecimal getTatBilAmt() {
		return tatBilAmt;
	}

	public void setTatBilAmt(BigDecimal tatBilAmt) {
		this.tatBilAmt = tatBilAmt;
	}

	public int getRecordNumber() {
		return recordNumber;
	}

	public void setRecordNumber(int recordNumber) {
		this.recordNumber = recordNumber;
	}

	public BigDecimal getCurrDue() {
		return currDue;
	}

	public void setCurrDue(BigDecimal currDue) {
		this.currDue = currDue;
	}

	public String getLastRcCycDue() {
		return lastRcCycDue;
	}

	public void setLastRcCycDue(String lastRcCycDue) {
		this.lastRcCycDue = lastRcCycDue;
	}

	public BigDecimal getAcctcracc() {
		return acctcracc;
	}

	public void setAcctcracc(BigDecimal acctcracc) {
		this.acctcracc = acctcracc;
	}

	public String getAcct24sts6() {
		return acct24sts.substring(0, 6);
	}

	public String getAcct24sts12() {
		return acct24sts.substring(6, 12);
	}

	public String getAcct24sts18() {
		return acct24sts.substring(12, 18);
	}

	public String getAcct24sts24() {
		return acct24sts.substring(18);
	}

	public String getProductCode() {
		return productCode;
	}

	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}

}
