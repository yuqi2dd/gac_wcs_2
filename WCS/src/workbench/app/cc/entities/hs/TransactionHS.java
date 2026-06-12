package workbench.app.cc.entities.hs;

import java.math.BigDecimal;
import java.util.Date;

public class TransactionHS implements java.io.Serializable {

	private String transEntitiyId;

	/* 主机批量文件 */
	private String txntbank;
	private String txntacct;
	private String txntcrdnbr;
	private Date txnttxndte;
	private String txnttxncde;
	private BigDecimal txntxnamt;
	private String cdesc;
	private String corgcurcde;
	private BigDecimal corgcuramt;
	private Date txntpstdte;
	private String txntxncur;

	/* 催收自定义字段 */
	private AccountHS accountHS;
	private String transCodeId;
	private Date createDate;
	private int recordNumber;

	public TransactionHS() {
	}

	public String getTransEntitiyId() {
		return this.transEntitiyId;
	}

	public void setTransEntitiyId(String transEntitiyId) {
		this.transEntitiyId = transEntitiyId;
	}

	public AccountHS getAccountHS() {
		return accountHS;
	}

	public void setAccountHS(AccountHS accountHS) {
		this.accountHS = accountHS;
	}

	public String getTxntbank() {
		return this.txntbank;
	}

	public void setTxntbank(String txntbank) {
		this.txntbank = txntbank;
	}

	public String getTxntacct() {
		return this.txntacct;
	}

	public void setTxntacct(String txntacct) {
		this.txntacct = txntacct;
	}

	public String getTxntcrdnbr() {
		return this.txntcrdnbr;
	}

	public void setTxntcrdnbr(String txntcrdnbr) {
		this.txntcrdnbr = txntcrdnbr;
	}

	public Date getTxnttxndte() {
		return this.txnttxndte;
	}

	public void setTxnttxndte(Date txnttxndte) {
		this.txnttxndte = txnttxndte;
	}

	public String getTxnttxncde() {
		return this.txnttxncde;
	}

	public void setTxnttxncde(String txnttxncde) {
		this.txnttxncde = txnttxncde;
	}

	public BigDecimal getTxntxnamt() {
		return this.txntxnamt;
	}

	public void setTxntxnamt(BigDecimal txntxnamt) {
		this.txntxnamt = txntxnamt;
	}

	public String getCdesc() {
		return this.cdesc;
	}

	public void setCdesc(String cdesc) {
		this.cdesc = cdesc;
	}

	public String getTransCodeId() {
		return this.transCodeId;
	}

	public void setTransCodeId(String transCodeId) {
		this.transCodeId = transCodeId;
	}

	public Date getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public int getRecordNumber() {
		return recordNumber;
	}

	public void setRecordNumber(int recordNumber) {
		this.recordNumber = recordNumber;
	}

	public String getCorgcurcde() {
		return corgcurcde;
	}

	public void setCorgcurcde(String corgcurcde) {
		this.corgcurcde = corgcurcde;
	}

	public BigDecimal getCorgcuramt() {
		return corgcuramt;
	}

	public void setCorgcuramt(BigDecimal corgcuramt) {
		this.corgcuramt = corgcuramt;
	}

	public Date getTxntpstdte() {
		return txntpstdte;
	}

	public void setTxntpstdte(Date txntpstdte) {
		this.txntpstdte = txntpstdte;
	}

	public String getTxntxncur() {
		return txntxncur;
	}

	public void setTxntxncur(String txntxncur) {
		this.txntxncur = txntxncur;
	}

}
