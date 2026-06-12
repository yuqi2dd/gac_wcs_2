package net.atos.wcs.entity.writeoff;

/**
 * Middlewriteoff entity. @author MyEclipse Persistence Tools
 */

public class Middlewriteoff implements java.io.Serializable {

	// Fields

	private Long seqno;
	private String contractno;
	private String borrowername;
	private Double approvedprincipal;
	private Double approvedinterest;
	private Double approvedodi;
	private Double approvedcharge;
	private Double approvedtotal;
	private String approveddate;
	private String requestdate;
	private String requestime;
	private String requestuserid;
	private String reqeustusername;
	private String requeststatus;
	private String requestwcsremark;
	private String requestcmsremark;
	private Double packageprincipal;
	private Double packageinterest;
	private Double packagecharge;
	private String requestpocessdate;
	private String requestpocesstime;

	// Constructors

	/** default constructor */
	public Middlewriteoff() {
	}

	/** minimal constructor */
	public Middlewriteoff(Long seqno) {
		this.seqno = seqno;
	}

	/** full constructor */
	public Middlewriteoff(Long seqno, String contractno, String borrowername,
			Double approvedprincipal, Double approvedinterest,
			Double approvedodi, Double approvedcharge, Double approvedtotal,
			String approveddate, String requestdate, String requestime,
			String requestuserid, String reqeustusername, String requeststatus,
			String requestwcsremark, String requestcmsremark,
			Double packageprincipal, Double packageinterest,
			Double packagecharge, String requestpocessdate,
			String requestpocesstime) {
		this.seqno = seqno;
		this.contractno = contractno;
		this.borrowername = borrowername;
		this.approvedprincipal = approvedprincipal;
		this.approvedinterest = approvedinterest;
		this.approvedodi = approvedodi;
		this.approvedcharge = approvedcharge;
		this.approvedtotal = approvedtotal;
		this.approveddate = approveddate;
		this.requestdate = requestdate;
		this.requestime = requestime;
		this.requestuserid = requestuserid;
		this.reqeustusername = reqeustusername;
		this.requeststatus = requeststatus;
		this.requestwcsremark = requestwcsremark;
		this.requestcmsremark = requestcmsremark;
		this.packageprincipal = packageprincipal;
		this.packageinterest = packageinterest;
		this.packagecharge = packagecharge;
		this.requestpocessdate = requestpocessdate;
		this.requestpocesstime = requestpocesstime;
	}

	// Property accessors

	public Long getSeqno() {
		return this.seqno;
	}

	public void setSeqno(Long seqno) {
		this.seqno = seqno;
	}

	public String getContractno() {
		return this.contractno;
	}

	public void setContractno(String contractno) {
		this.contractno = contractno;
	}

	public String getBorrowername() {
		return this.borrowername;
	}

	public void setBorrowername(String borrowername) {
		this.borrowername = borrowername;
	}

	public Double getApprovedprincipal() {
		return this.approvedprincipal;
	}

	public void setApprovedprincipal(Double approvedprincipal) {
		this.approvedprincipal = approvedprincipal;
	}

	public Double getApprovedinterest() {
		return this.approvedinterest;
	}

	public void setApprovedinterest(Double approvedinterest) {
		this.approvedinterest = approvedinterest;
	}

	public Double getApprovedodi() {
		return this.approvedodi;
	}

	public void setApprovedodi(Double approvedodi) {
		this.approvedodi = approvedodi;
	}

	public Double getApprovedcharge() {
		return this.approvedcharge;
	}

	public void setApprovedcharge(Double approvedcharge) {
		this.approvedcharge = approvedcharge;
	}

	public Double getApprovedtotal() {
		return this.approvedtotal;
	}

	public void setApprovedtotal(Double approvedtotal) {
		this.approvedtotal = approvedtotal;
	}

	public String getApproveddate() {
		return this.approveddate;
	}

	public void setApproveddate(String approveddate) {
		this.approveddate = approveddate;
	}

	public String getRequestdate() {
		return this.requestdate;
	}

	public void setRequestdate(String requestdate) {
		this.requestdate = requestdate;
	}

	public String getRequestime() {
		return this.requestime;
	}

	public void setRequestime(String requestime) {
		this.requestime = requestime;
	}

	public String getRequestuserid() {
		return this.requestuserid;
	}

	public void setRequestuserid(String requestuserid) {
		this.requestuserid = requestuserid;
	}

	public String getReqeustusername() {
		return this.reqeustusername;
	}

	public void setReqeustusername(String reqeustusername) {
		this.reqeustusername = reqeustusername;
	}

	public String getRequeststatus() {
		return this.requeststatus;
	}

	public void setRequeststatus(String requeststatus) {
		this.requeststatus = requeststatus;
	}

	public String getRequestwcsremark() {
		return this.requestwcsremark;
	}

	public void setRequestwcsremark(String requestwcsremark) {
		this.requestwcsremark = requestwcsremark;
	}

	public String getRequestcmsremark() {
		return this.requestcmsremark;
	}

	public void setRequestcmsremark(String requestcmsremark) {
		this.requestcmsremark = requestcmsremark;
	}

	public Double getPackageprincipal() {
		return this.packageprincipal;
	}

	public void setPackageprincipal(Double packageprincipal) {
		this.packageprincipal = packageprincipal;
	}

	public Double getPackageinterest() {
		return this.packageinterest;
	}

	public void setPackageinterest(Double packageinterest) {
		this.packageinterest = packageinterest;
	}

	public Double getPackagecharge() {
		return this.packagecharge;
	}

	public void setPackagecharge(Double packagecharge) {
		this.packagecharge = packagecharge;
	}

	public String getRequestpocessdate() {
		return this.requestpocessdate;
	}

	public void setRequestpocessdate(String requestpocessdate) {
		this.requestpocessdate = requestpocessdate;
	}

	public String getRequestpocesstime() {
		return this.requestpocesstime;
	}

	public void setRequestpocesstime(String requestpocesstime) {
		this.requestpocesstime = requestpocesstime;
	}

}