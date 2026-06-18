package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "CM_CUSTOMER")
public class Customer {

    @Id
    @Column(name = "CUST_ENTITY_ID", length = 20)
    private String custEntityId;

    @Column(name = "CUSTBANK", nullable = false, length = 4)
    private String custbank;

    @Column(name = "CUSTNBR", nullable = false, length = 16)
    private String custnbr;

    @Column(name = "CUSTTYPE", nullable = false, length = 2)
    private String custtype;

    @Column(name = "CUSTIDNBR", nullable = false, length = 18)
    private String custidnbr;

    @Column(name = "CUSTLNAME", nullable = false, length = 45)
    private String custlname;

    @Column(name = "CUSTENAME", nullable = false, length = 30)
    private String custename;

    @Column(name = "CUSTSEX", nullable = false, length = 1)
    private String custsex;

    @Column(name = "CUSTPHONE", nullable = false, length = 15)
    private String custphone;

    @Column(name = "CUSTMPHONE", nullable = false, length = 15)
    private String custmphone;

    @Column(name = "CUSTEMP", nullable = false, length = 75)
    private String custemp;

    @Column(name = "CUSTEMPTEL", nullable = false, length = 15)
    private String custemptel;

    @Column(name = "CUSTMADDR1", nullable = false, length = 45)
    private String custmaddr1;

    @Column(name = "CUSTMADDR2", nullable = false, length = 45)
    private String custmaddr2;

    @Column(name = "CUSTMADDR3", nullable = false, length = 45)
    private String custmaddr3;

    @Column(name = "CUSTMADDR4", nullable = false, length = 45)
    private String custmaddr4;

    @Column(name = "CUSTMCITY", nullable = false, length = 30)
    private String custmcity;

    @Column(name = "CUSTMPROV", nullable = false, length = 30)
    private String custmprov;

    @Column(name = "CUSTMZIP", nullable = false, length = 6)
    private String custmzip;

    @Column(name = "CUSTADDR1", nullable = false, length = 45)
    private String custaddr1;

    @Column(name = "CUSTADDR2", nullable = false, length = 45)
    private String custaddr2;

    @Column(name = "CUSTADDR3", nullable = false, length = 45)
    private String custaddr3;

    @Column(name = "CUSTADDR4", nullable = false, length = 45)
    private String custaddr4;

    @Column(name = "CUSTCITY", nullable = false, length = 30)
    private String custcity;

    @Column(name = "CUSTPROV", nullable = false, length = 30)
    private String custprov;

    @Column(name = "CUSTZIP", nullable = false, length = 6)
    private String custzip;

    @Column(name = "CUSTEMPA1", nullable = false, length = 45)
    private String custempa1;

    @Column(name = "CUSTEMPA2", nullable = false, length = 45)
    private String custempa2;

    @Column(name = "CUSTEMPAZ", nullable = false, length = 6)
    private String custempaz;

    @Column(name = "CUSTGLNAM", nullable = false, length = 45)
    private String custglnam;

    @Column(name = "CUSTGLRLN", nullable = false, length = 15)
    private String custglrln;

    @Column(name = "CUSTGEMPTL", nullable = false, length = 15)
    private String custgemptl;

    @Column(name = "CUSTGADDR1", nullable = false, length = 45)
    private String custgaddr1;

    @Column(name = "CUSTGADDR2", nullable = false, length = 45)
    private String custgaddr2;

    @Column(name = "CUSTGCITY", nullable = false, length = 30)
    private String custgcity;

    @Column(name = "CUSTGPROV", nullable = false, length = 30)
    private String custgprov;

    @Column(name = "CUSTGZIP", nullable = false, length = 6)
    private String custgzip;

    @Column(name = "CUSTGEMP", nullable = false, length = 45)
    private String custgemp;

    @Column(name = "CUSTGEMPA1", nullable = false, length = 45)
    private String custgempa1;

    @Column(name = "CUSTGEMPA2", nullable = false, length = 45)
    private String custgempa2;

    @Column(name = "CUSTGEMPAZ", nullable = false, length = 6)
    private String custgempaz;

    @Column(name = "CUSTGOCC", length = 21)
    private String custgocc;

    @Column(name = "CUSTEMAIL", nullable = false, length = 60)
    private String custemail;

    @Column(name = "CUSTMEMO", nullable = false, length = 114)
    private String custmemo;

    @Column(name = "CUSTANNSAL", nullable = false, precision = 15)
    private BigDecimal custannsal;

    @Column(name = "CUSTCRLMTT", nullable = false, precision = 15)
    private BigDecimal custcrlmtt;

    @Column(name = "CUSTCRLMTP", nullable = false, precision = 15)
    private BigDecimal custcrlmtp;

    @Column(name = "CUSTCNAME", length = 45)
    private String custcname;

    @Column(name = "CUSTCBUSI", length = 24)
    private String custcbusi;

    @Column(name = "CUSTCTEL", length = 15)
    private String custctel;

    @Temporal(TemporalType.DATE)
    @Column(name = "CUSTCREGD")
    private Date custcregd;

    @Column(name = "CUSTCREGN", length = 24)
    private String custcregn;

    @Column(name = "CUSTCCONT", length = 33)
    private String custccont;

    @Column(name = "CUSTCBANK", length = 30)
    private String custcbank;

    @Column(name = "CUSTCBKACT", length = 25)
    private String custcbkact;

    @Column(name = "DEFAULT_ADDRESS", nullable = false, length = 1)
    private String defaultAddress;

    @Column(name = "REJECT_FLAG", length = 2)
    private String rejectFlag;

    @Column(name = "REJECT_TYPE", length = 10)
    private String rejectType;

    @Column(name = "CUSTOMIZE_ADDRESS", length = 45)
    private String customizeAddress;

    @Column(name = "CUSOMIZE_POSTCODE", length = 6)
    private String customizePostcode;

    @Column(name = "UPDATE_FLAG", length = 1)
    private String updateFlag;

    @Temporal(TemporalType.DATE)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "UPDATE_DATE")
    private Date updateDate;

    @Column(name = "CUSTIDTYPE", nullable = false, length = 1)
    private String custidtype;

    @Column(name = "CUSTWRKID", nullable = false, length = 21)
    private String custwrkid;

    @Column(name = "CUSTMATST", nullable = false, length = 1)
    private String custmatst;

    @Column(name = "CUSTOCC", nullable = false, length = 21)
    private String custocc;

    @Column(name = "CUSTEMPA3", nullable = false, length = 45)
    private String custempa3;

    @Column(name = "CUSTEMPA4", nullable = false, length = 45)
    private String custempa4;

    @Column(name = "CUSTEMPCTC", nullable = false, length = 30)
    private String custempctc;

    @Column(name = "CUSTRFNAME", nullable = false, length = 45)
    private String custrfname;

    @Column(name = "CUSTRFRLN", nullable = false, length = 1)
    private String custrfrln;

    @Column(name = "CUSTRFOFPN", nullable = false, length = 15)
    private String custrfofpn;

    @Column(name = "CUSTRFMBLP", nullable = false, length = 15)
    private String custrfmblp;

    @Column(name = "CUSTRFPHNO", nullable = false, length = 15)
    private String custrfphno;

    @Column(name = "CUSTGENAM", nullable = false, length = 30)
    private String custgenam;

    @Column(name = "CUSTGPHONE", nullable = false, length = 15)
    private String custgphone;

    @Column(name = "CUSTGWRKID", nullable = false, length = 21)
    private String custgwrkid;

    @Column(name = "CUSTCSTCLS", nullable = false, length = 1)
    private String custcstcls;

    @Column(name = "CUSRTYPE", nullable = false, length = 4)
    private String cusrtype;

    @Column(name = "RECORD_NUMBER")
    private Integer recordNumber;

    @Temporal(TemporalType.DATE)
    @Column(name = "CUSTDOB")
    private Date custdob;

    @Column(name = "CUSTNATIO", length = 3)
    private String custnatio;

    @Column(name = "CUSTCRLMT")
    private BigDecimal custcrlmt;

    @Column(name = "CUSTCHLMT")
    private BigDecimal custchlmt;

    @Column(name = "CUSTGSEX", length = 1)
    private String custgsex;

    @Column(name = "CUSTGMATST", length = 1)
    private String custgmatst;

    public String getCustEntityId() {
        return custEntityId;
    }

    public void setCustEntityId(String custEntityId) {
        this.custEntityId = custEntityId;
    }

    public String getCustbank() {
        return custbank;
    }

    public void setCustbank(String custbank) {
        this.custbank = custbank;
    }

    public String getCustnbr() {
        return custnbr;
    }

    public void setCustnbr(String custnbr) {
        this.custnbr = custnbr;
    }

    public String getCusttype() {
        return custtype;
    }

    public void setCusttype(String custtype) {
        this.custtype = custtype;
    }

    public String getCustidnbr() {
        return custidnbr;
    }

    public void setCustidnbr(String custidnbr) {
        this.custidnbr = custidnbr;
    }

    public String getCustlname() {
        return custlname;
    }

    public void setCustlname(String custlname) {
        this.custlname = custlname;
    }

    public String getCustename() {
        return custename;
    }

    public void setCustename(String custename) {
        this.custename = custename;
    }

    public String getCustsex() {
        return custsex;
    }

    public void setCustsex(String custsex) {
        this.custsex = custsex;
    }

    public String getCustphone() {
        return custphone;
    }

    public void setCustphone(String custphone) {
        this.custphone = custphone;
    }

    public String getCustmphone() {
        return custmphone;
    }

    public void setCustmphone(String custmphone) {
        this.custmphone = custmphone;
    }

    public String getCustemp() {
        return custemp;
    }

    public void setCustemp(String custemp) {
        this.custemp = custemp;
    }

    public String getCustemptel() {
        return custemptel;
    }

    public void setCustemptel(String custemptel) {
        this.custemptel = custemptel;
    }

    public String getCustmaddr1() {
        return custmaddr1;
    }

    public void setCustmaddr1(String custmaddr1) {
        this.custmaddr1 = custmaddr1;
    }

    public String getCustmaddr2() {
        return custmaddr2;
    }

    public void setCustmaddr2(String custmaddr2) {
        this.custmaddr2 = custmaddr2;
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

    public String getCustmcity() {
        return custmcity;
    }

    public void setCustmcity(String custmcity) {
        this.custmcity = custmcity;
    }

    public String getCustmprov() {
        return custmprov;
    }

    public void setCustmprov(String custmprov) {
        this.custmprov = custmprov;
    }

    public String getCustmzip() {
        return custmzip;
    }

    public void setCustmzip(String custmzip) {
        this.custmzip = custmzip;
    }

    public String getCustaddr1() {
        return custaddr1;
    }

    public void setCustaddr1(String custaddr1) {
        this.custaddr1 = custaddr1;
    }

    public String getCustaddr2() {
        return custaddr2;
    }

    public void setCustaddr2(String custaddr2) {
        this.custaddr2 = custaddr2;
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

    public String getCustcity() {
        return custcity;
    }

    public void setCustcity(String custcity) {
        this.custcity = custcity;
    }

    public String getCustprov() {
        return custprov;
    }

    public void setCustprov(String custprov) {
        this.custprov = custprov;
    }

    public String getCustzip() {
        return custzip;
    }

    public void setCustzip(String custzip) {
        this.custzip = custzip;
    }

    public String getCustempa1() {
        return custempa1;
    }

    public void setCustempa1(String custempa1) {
        this.custempa1 = custempa1;
    }

    public String getCustempa2() {
        return custempa2;
    }

    public void setCustempa2(String custempa2) {
        this.custempa2 = custempa2;
    }

    public String getCustempaz() {
        return custempaz;
    }

    public void setCustempaz(String custempaz) {
        this.custempaz = custempaz;
    }

    public String getCustglnam() {
        return custglnam;
    }

    public void setCustglnam(String custglnam) {
        this.custglnam = custglnam;
    }

    public String getCustglrln() {
        return custglrln;
    }

    public void setCustglrln(String custglrln) {
        this.custglrln = custglrln;
    }

    public String getCustgemptl() {
        return custgemptl;
    }

    public void setCustgemptl(String custgemptl) {
        this.custgemptl = custgemptl;
    }

    public String getCustgaddr1() {
        return custgaddr1;
    }

    public void setCustgaddr1(String custgaddr1) {
        this.custgaddr1 = custgaddr1;
    }

    public String getCustgaddr2() {
        return custgaddr2;
    }

    public void setCustgaddr2(String custgaddr2) {
        this.custgaddr2 = custgaddr2;
    }

    public String getCustgcity() {
        return custgcity;
    }

    public void setCustgcity(String custgcity) {
        this.custgcity = custgcity;
    }

    public String getCustgprov() {
        return custgprov;
    }

    public void setCustgprov(String custgprov) {
        this.custgprov = custgprov;
    }

    public String getCustgzip() {
        return custgzip;
    }

    public void setCustgzip(String custgzip) {
        this.custgzip = custgzip;
    }

    public String getCustgemp() {
        return custgemp;
    }

    public void setCustgemp(String custgemp) {
        this.custgemp = custgemp;
    }

    public String getCustgempa1() {
        return custgempa1;
    }

    public void setCustgempa1(String custgempa1) {
        this.custgempa1 = custgempa1;
    }

    public String getCustgempa2() {
        return custgempa2;
    }

    public void setCustgempa2(String custgempa2) {
        this.custgempa2 = custgempa2;
    }

    public String getCustgempaz() {
        return custgempaz;
    }

    public void setCustgempaz(String custgempaz) {
        this.custgempaz = custgempaz;
    }

    public String getCustgocc() {
        return custgocc;
    }

    public void setCustgocc(String custgocc) {
        this.custgocc = custgocc;
    }

    public String getCustemail() {
        return custemail;
    }

    public void setCustemail(String custemail) {
        this.custemail = custemail;
    }

    public String getCustmemo() {
        return custmemo;
    }

    public void setCustmemo(String custmemo) {
        this.custmemo = custmemo;
    }

    public BigDecimal getCustannsal() {
        return custannsal;
    }

    public void setCustannsal(BigDecimal custannsal) {
        this.custannsal = custannsal;
    }

    public BigDecimal getCustcrlmtt() {
        return custcrlmtt;
    }

    public void setCustcrlmtt(BigDecimal custcrlmtt) {
        this.custcrlmtt = custcrlmtt;
    }

    public BigDecimal getCustcrlmtp() {
        return custcrlmtp;
    }

    public void setCustcrlmtp(BigDecimal custcrlmtp) {
        this.custcrlmtp = custcrlmtp;
    }

    public String getCustcname() {
        return custcname;
    }

    public void setCustcname(String custcname) {
        this.custcname = custcname;
    }

    public String getCustcbusi() {
        return custcbusi;
    }

    public void setCustcbusi(String custcbusi) {
        this.custcbusi = custcbusi;
    }

    public String getCustctel() {
        return custctel;
    }

    public void setCustctel(String custctel) {
        this.custctel = custctel;
    }

    public Date getCustcregd() {
        return custcregd;
    }

    public void setCustcregd(Date custcregd) {
        this.custcregd = custcregd;
    }

    public String getCustcregn() {
        return custcregn;
    }

    public void setCustcregn(String custcregn) {
        this.custcregn = custcregn;
    }

    public String getCustccont() {
        return custccont;
    }

    public void setCustccont(String custccont) {
        this.custccont = custccont;
    }

    public String getCustcbank() {
        return custcbank;
    }

    public void setCustcbank(String custcbank) {
        this.custcbank = custcbank;
    }

    public String getCustcbkact() {
        return custcbkact;
    }

    public void setCustcbkact(String custcbkact) {
        this.custcbkact = custcbkact;
    }

    public String getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(String defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public String getRejectFlag() {
        return rejectFlag;
    }

    public void setRejectFlag(String rejectFlag) {
        this.rejectFlag = rejectFlag;
    }

    public String getRejectType() {
        return rejectType;
    }

    public void setRejectType(String rejectType) {
        this.rejectType = rejectType;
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

    public String getUpdateFlag() {
        return updateFlag;
    }

    public void setUpdateFlag(String updateFlag) {
        this.updateFlag = updateFlag;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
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

    public Integer getRecordNumber() {
        return recordNumber;
    }

    public void setRecordNumber(Integer recordNumber) {
        this.recordNumber = recordNumber;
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
}
