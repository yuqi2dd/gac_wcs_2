package net.atos.wcs.entity.pbc;

/**
 * 职业资格记录
 */
public class ProfessionalRec {
    private String qualifyName;//职业资格名称
    private String grade;//等级
    private String getDate;//获得日期
    private String dueDate;//到期日期
    private String revocationDate;//吊销日期
    private String authority;//颁发机构
    private String institutionLocated;//机构所在地

    public String getQualifyName() {
        return qualifyName;
    }

    public void setQualifyName(String qualifyName) {
        this.qualifyName = qualifyName;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getGetDate() {
        return getDate;
    }

    public void setGetDate(String getDate) {
        this.getDate = getDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getRevocationDate() {
        return revocationDate;
    }

    public void setRevocationDate(String revocationDate) {
        this.revocationDate = revocationDate;
    }

    public String getAuthority() {
        return authority;
    }

    public void setAuthority(String authority) {
        this.authority = authority;
    }

    public String getInstitutionLocated() {
        return institutionLocated;
    }

    public void setInstitutionLocated(String institutionLocated) {
        this.institutionLocated = institutionLocated;
    }
}
