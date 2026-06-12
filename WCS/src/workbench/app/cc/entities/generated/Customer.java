package workbench.app.cc.entities.generated;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class Customer implements java.io.Serializable {

	private String custEntityId;

	/* 主机文件字段 */
	private String updateFlag;
	private String custbank;
	private String custnbr;
	private String custtype;
	private String custidtype; // @CITIC
	private String custidnbr;
	private String custwrkid; // @CITIC
	private String custlname;
	private String custename;
	private String custsex;
	private String custmatst; // @CITIC
	private String custphone;
	private String custmphone;
	private String custemp;
	private String custocc; // @CITIC
	private String custemptel;
	private String custmaddr1;
	private String custmaddr2;
	private String custmaddr3;
	private String custmaddr4;
	private String custmcity;
	private String custmprov;
	private String custmzip;
	private String custaddr1;
	private String custaddr2;
	private String custaddr3;
	private String custaddr4;
	private String custcity;
	private String custprov;
	private String custzip;
	private String custempa1;
	private String custempa2;
	private String custempa3; //@CITIC
	private String custempa4; //@CITIC
	private String custempaz;
	private String custempctc; //@CITIC
	private String custrfname;//@CITIC
	private String custrfrln;//@CITIC
	private String custrfofpn;//@CITIC
	private String custrfmblp;//@CITIC
	private String custrfphno;//@CITIC
	private String custglnam;
	private String custgenam;//@CITIC
	private String custglrln;
	private String custgemptl;
	private String custgaddr1;
	private String custgaddr2;
	private String custgcity;
	private String custgprov;
	private String custgzip;
	private String custgemp;
	private String custgempa1;
	private String custgempa2;
	private String custgempaz;
	private String custgocc;
	private String custgphone;//@CITIC
	private String custgwrkid;//@CITIC
	private String custemail;
	private String custmemo;
	private BigDecimal custannsal;
	private BigDecimal custcrlmtt;
	private BigDecimal custcrlmtp;
	private String custcname;
	private String custcbusi;
	private String custctel;
	private Date custcregd;
	private String custcregn;
	private String custccont;
	private String custcbank;
	private String custcbkact;
	private String custcstcls;//@CITIC
	private String cusrtype;//@CITIC
	private Date custdob; //@CITIC
	private String custnatio; //@CITIC
	private BigDecimal custcrlmt; //@CITIC
	private BigDecimal custchlmt; //@CITIC
	private String custgsex; //@CITIC
	private String custgmatst; //@CITIC

	/* 中信忽略字段 不再提供 */
	// private String custcmemo;
	// private String custvip;
	// private String custopscnt;
	// private String custfbank;
	// private String custfbkact;
	// private Integer custstmtcy;

	/* 催收自定义字段 */
	private String defaultAddress;
	private String rejectFlag;
	private String rejectType;
	private String customizeAddress;
	private String customizePostcode;

	private Date createDate;
	private Date updateDate;

	private int recordNumber;

	private Set caseSums = new HashSet(0);

	public Customer() {
		super();
	}

	public String getCustEntityId() {
		return this.custEntityId;
	}

	public void setCustEntityId(String custEntityId) {
		this.custEntityId = custEntityId;
	}

	public String getCustbank() {
		return this.custbank;
	}

	public void setCustbank(String custbank) {
		this.custbank = custbank;
	}

	public String getCustnbr() {
		return this.custnbr;
	}

	public void setCustnbr(String custnbr) {
		this.custnbr = custnbr;
	}

	public String getCusttype() {
		return this.custtype;
	}

	public void setCusttype(String custtype) {
		this.custtype = custtype;
	}

	public String getCustidnbr() {
		return this.custidnbr;
	}

	public void setCustidnbr(String custidnbr) {
		this.custidnbr = custidnbr;
	}

	public String getCustlname() {
		return this.custlname;
	}

	public void setCustlname(String custlname) {
		this.custlname = custlname;
	}

	public String getCustename() {
		return this.custename;
	}

	public void setCustename(String custename) {
		this.custename = custename;
	}

	public String getCustsex() {
		return this.custsex;
	}

	public void setCustsex(String custsex) {
		this.custsex = custsex;
	}

	public String getCustphone() {
		return this.custphone;
	}

	public void setCustphone(String custphone) {
		this.custphone = custphone;
	}

	public String getCustmphone() {
		return this.custmphone;
	}

	public void setCustmphone(String custmphone) {
		this.custmphone = custmphone;
	}

	public String getCustemp() {
		return this.custemp;
	}

	public void setCustemp(String custemp) {
		this.custemp = custemp;
	}

	public String getCustemptel() {
		return this.custemptel;
	}

	public void setCustemptel(String custemptel) {
		this.custemptel = custemptel;
	}

	public String getCustmaddr() {
		return this.custmaddr1 + this.custmaddr2 + this.custmaddr3 + this.custmaddr4;
	}

	public String getCustmaddr1() {
		return this.custmaddr1;
	}

	public void setCustmaddr1(String custmaddr1) {
		this.custmaddr1 = custmaddr1;
	}

	public String getCustmaddr2() {
		return this.custmaddr2;
	}

	public void setCustmaddr2(String custmaddr2) {
		this.custmaddr2 = custmaddr2;
	}

	public String getCustmcity() {
		return this.custmcity;
	}

	public void setCustmcity(String custmcity) {
		this.custmcity = custmcity;
	}

	public String getCustmprov() {
		return this.custmprov;
	}

	public void setCustmprov(String custmprov) {
		this.custmprov = custmprov;
	}

	public String getCustmzip() {
		return this.custmzip;
	}

	public void setCustmzip(String custmzip) {
		this.custmzip = custmzip;
	}

	public String getCustaddr() {
		return this.custaddr1 + this.custaddr2 + this.custaddr3 + this.custaddr4;
	}

	public String getCustaddr1() {
		return this.custaddr1;
	}

	public void setCustaddr1(String custaddr1) {
		this.custaddr1 = custaddr1;
	}

	public String getCustaddr2() {
		return this.custaddr2;
	}

	public void setCustaddr2(String custaddr2) {
		this.custaddr2 = custaddr2;
	}

	public String getCustcity() {
		return this.custcity;
	}

	public void setCustcity(String custcity) {
		this.custcity = custcity;
	}

	public String getCustprov() {
		return this.custprov;
	}

	public void setCustprov(String custprov) {
		this.custprov = custprov;
	}

	public String getCustzip() {
		return this.custzip;
	}

	public void setCustzip(String custzip) {
		this.custzip = custzip;
	}

	public String getCustempa1() {
		return this.custempa1;
	}

	public void setCustempa1(String custempa1) {
		this.custempa1 = custempa1;
	}

	public String getCustempa2() {
		return this.custempa2;
	}

	public void setCustempa2(String custempa2) {
		this.custempa2 = custempa2;
	}

	public String getCustempaz() {
		return this.custempaz;
	}

	public void setCustempaz(String custempaz) {
		this.custempaz = custempaz;
	}

	public String getCustglnam() {
		return this.custglnam;
	}

	public void setCustglnam(String custglnam) {
		this.custglnam = custglnam;
	}

	public String getCustglrln() {
		return this.custglrln;
	}

	public void setCustglrln(String custglrln) {
		this.custglrln = custglrln;
	}

	public String getCustgemptl() {
		return this.custgemptl;
	}

	public void setCustgemptl(String custgemptl) {
		this.custgemptl = custgemptl;
	}

	public String getCustgaddr() {
		return this.custgaddr1 + this.custgaddr2;
	}

	public String getCustgaddr1() {
		return this.custgaddr1;
	}

	public void setCustgaddr1(String custgaddr1) {
		this.custgaddr1 = custgaddr1;
	}

	public String getCustgaddr2() {
		return this.custgaddr2;
	}

	public void setCustgaddr2(String custgaddr2) {
		this.custgaddr2 = custgaddr2;
	}

	public String getCustgcity() {
		return this.custgcity;
	}

	public void setCustgcity(String custgcity) {
		this.custgcity = custgcity;
	}

	public String getCustgprov() {
		return this.custgprov;
	}

	public void setCustgprov(String custgprov) {
		this.custgprov = custgprov;
	}

	public String getCustgzip() {
		return this.custgzip;
	}

	public void setCustgzip(String custgzip) {
		this.custgzip = custgzip;
	}

	public String getCustgemp() {
		return this.custgemp;
	}

	public void setCustgemp(String custgemp) {
		this.custgemp = custgemp;
	}

	public String getCustgempa() {
		return this.custgempa1 + this.custempa2;
	}

	public String getCustgempa1() {
		return this.custgempa1;
	}

	public String getCustempa() {
		return this.custempa1 + this.custempa2 + this.custempa3 + this.custempa4;
	}

	public void setCustgempa1(String custgempa1) {
		this.custgempa1 = custgempa1;
	}

	public String getCustgempa2() {
		return this.custgempa2;
	}

	public void setCustgempa2(String custgempa2) {
		this.custgempa2 = custgempa2;
	}

	public String getCustgempaz() {
		return this.custgempaz;
	}

	public void setCustgempaz(String custgempaz) {
		this.custgempaz = custgempaz;
	}

	public String getCustgocc() {
		return this.custgocc;
	}

	public void setCustgocc(String custgocc) {
		this.custgocc = custgocc;
	}

	public String getCustemail() {
		return this.custemail;
	}

	public void setCustemail(String custemail) {
		this.custemail = custemail;
	}

	public String getCustmemo() {
		return this.custmemo;
	}

	public void setCustmemo(String custmemo) {
		this.custmemo = custmemo;
	}

	public BigDecimal getCustannsal() {
		return this.custannsal;
	}

	public void setCustannsal(BigDecimal custannsal) {
		this.custannsal = custannsal;
	}

	public BigDecimal getCustcrlmtt() {
		return this.custcrlmtt;
	}

	public void setCustcrlmtt(BigDecimal custcrlmtt) {
		this.custcrlmtt = custcrlmtt;
	}

	public BigDecimal getCustcrlmtp() {
		return this.custcrlmtp;
	}

	public void setCustcrlmtp(BigDecimal custcrlmtp) {
		this.custcrlmtp = custcrlmtp;
	}

	public String getCustcname() {
		return this.custcname;
	}

	public void setCustcname(String custcname) {
		this.custcname = custcname;
	}

	public String getCustcbusi() {
		return this.custcbusi;
	}

	public void setCustcbusi(String custcbusi) {
		this.custcbusi = custcbusi;
	}

	public String getCustctel() {
		return this.custctel;
	}

	public void setCustctel(String custctel) {
		this.custctel = custctel;
	}

	public Date getCustcregd() {
		return this.custcregd;
	}

	public void setCustcregd(Date custcregd) {
		this.custcregd = custcregd;
	}

	public String getCustcregn() {
		return this.custcregn;
	}

	public void setCustcregn(String custcregn) {
		this.custcregn = custcregn;
	}

	public String getCustccont() {
		return this.custccont;
	}

	public void setCustccont(String custccont) {
		this.custccont = custccont;
	}

	public String getCustcbank() {
		return this.custcbank;
	}

	public void setCustcbank(String custcbank) {
		this.custcbank = custcbank;
	}

	public String getCustcbkact() {
		return this.custcbkact;
	}

	public void setCustcbkact(String custcbkact) {
		this.custcbkact = custcbkact;
	}

	public String getDefaultAddress() {
		return this.defaultAddress;
	}

	public void setDefaultAddress(String defaultAddress) {
		this.defaultAddress = defaultAddress;
	}

	public String getRejectFlag() {
		return this.rejectFlag;
	}

	public void setRejectFlag(String rejectFlag) {
		this.rejectFlag = rejectFlag;
	}

	public String getRejectType() {
		return this.rejectType;
	}

	public void setRejectType(String rejectType) {
		this.rejectType = rejectType;
	}

	public String getUpdateFlag() {
		return this.updateFlag;
	}

	public void setUpdateFlag(String updateFlag) {
		this.updateFlag = updateFlag;
	}

	public Date getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getUpdateDate() {
		return this.updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Set getCaseSums() {
		return this.caseSums;
	}

	public void setCaseSums(Set caseSums) {
		this.caseSums = caseSums;
	}

	public String getCustomizeAddress() {
		return customizeAddress;
	}

	public void setCustomizeAddress(String customizeAddress) {
		this.customizeAddress = customizeAddress;
	}

	public String getCustomizePostcode() {
		return customizePostcode;
	}

	public void setCustomizePostcode(String customizePostcode) {
		this.customizePostcode = customizePostcode;
	}

	public String getCustidtype() {
		return custidtype;
	}

	public void setCustidtype(String custidtype) {
		this.custidtype = custidtype;
	}

	public String getCustwrkid() {
		return custwrkid;
	}

	public void setCustwrkid(String custwrkid) {
		this.custwrkid = custwrkid;
	}

	public String getCustmatst() {
		return custmatst;
	}

	public void setCustmatst(String custmatst) {
		this.custmatst = custmatst;
	}

	public String getCustocc() {
		return custocc;
	}

	public void setCustocc(String custocc) {
		this.custocc = custocc;
	}

	public String getCustempa3() {
		return custempa3;
	}

	public void setCustempa3(String custempa3) {
		this.custempa3 = custempa3;
	}

	public String getCustempa4() {
		return custempa4;
	}

	public void setCustempa4(String custempa4) {
		this.custempa4 = custempa4;
	}

	public String getCustempctc() {
		return custempctc;
	}

	public void setCustempctc(String custempctc) {
		this.custempctc = custempctc;
	}

	public String getCustrfname() {
		return custrfname;
	}

	public void setCustrfname(String custrfname) {
		this.custrfname = custrfname;
	}

	public String getCustrfrln() {
		return custrfrln;
	}

	public void setCustrfrln(String custrfrln) {
		this.custrfrln = custrfrln;
	}

	public String getCustrfofpn() {
		return custrfofpn;
	}

	public void setCustrfofpn(String custrfofpn) {
		this.custrfofpn = custrfofpn;
	}

	public String getCustrfmblp() {
		return custrfmblp;
	}

	public void setCustrfmblp(String custrfmblp) {
		this.custrfmblp = custrfmblp;
	}

	public String getCustrfphno() {
		return custrfphno;
	}

	public void setCustrfphno(String custrfphno) {
		this.custrfphno = custrfphno;
	}

	public String getCustgenam() {
		return custgenam;
	}

	public void setCustgenam(String custgenam) {
		this.custgenam = custgenam;
	}

	public String getCustgphone() {
		return custgphone;
	}

	public void setCustgphone(String custgphone) {
		this.custgphone = custgphone;
	}

	public String getCustgwrkid() {
		return custgwrkid;
	}

	public void setCustgwrkid(String custgwrkid) {
		this.custgwrkid = custgwrkid;
	}

	public String getCustcstcls() {
		return custcstcls;
	}

	public void setCustcstcls(String custcstcls) {
		this.custcstcls = custcstcls;
	}

	public String getCusrtype() {
		return cusrtype;
	}

	public void setCusrtype(String cusrtype) {
		this.cusrtype = cusrtype;
	}

	public int getRecordNumber() {
		return recordNumber;
	}

	public void setRecordNumber(int recordNumber) {
		this.recordNumber = recordNumber;
	}

	public String getCustmaddrAll() {		

		String custmaddrAll=custmaddr1+custmaddr2+custmaddr3+custmaddr4;
		return custmaddrAll;
	}

	public String getCustaddrAll() {
	
		String custaddrAll=custaddr1+custaddr2+custaddr3+custaddr4;
		return custaddrAll;
	}

	public String getCustempaAll() {

		String custempaAll=custempa1+custempa2+custempa3+custempa4;
		return custempaAll;
	}

	public String getCustgempaAll() {

		String custaddrAll=custgempa1+custgempa2;
		return custaddrAll;
	}

	public Date getCustdob() {
		return custdob;
	}

	public void setCustdob(Date custdob) {
		this.custdob = custdob;
	}

	public String getCustnatio() {
		return custnatio;
	}

	public void setCustnatio(String custnatio) {
		this.custnatio = custnatio;
	}

	public BigDecimal getCustcrlmt() {
		return custcrlmt;
	}

	public void setCustcrlmt(BigDecimal custcrlmt) {
		this.custcrlmt = custcrlmt;
	}

	public BigDecimal getCustchlmt() {
		return custchlmt;
	}

	public void setCustchlmt(BigDecimal custchlmt) {
		this.custchlmt = custchlmt;
	}

	public String getCustgsex() {
		return custgsex;
	}

	public void setCustgsex(String custgsex) {
		this.custgsex = custgsex;
	}

	public String getCustgmatst() {
		return custgmatst;
	}

	public void setCustgmatst(String custgmatst) {
		this.custgmatst = custgmatst;
	}

	public String getCustmaddr3() {
		return custmaddr3;
	}

	public void setCustmaddr3(String custmaddr3) {
		this.custmaddr3 = custmaddr3;
	}

	public String getCustmaddr4() {
		return custmaddr4;
	}

	public void setCustmaddr4(String custmaddr4) {
		this.custmaddr4 = custmaddr4;
	}

	public String getCustaddr3() {
		return custaddr3;
	}

	public void setCustaddr3(String custaddr3) {
		this.custaddr3 = custaddr3;
	}

	public String getCustaddr4() {
		return custaddr4;
	}

	public void setCustaddr4(String custaddr4) {
		this.custaddr4 = custaddr4;
	}

}
