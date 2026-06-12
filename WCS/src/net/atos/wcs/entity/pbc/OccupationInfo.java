package net.atos.wcs.entity.pbc;

/**
 * 职业信息
 */
public class OccupationInfo {
    //工作单位
    private String company;
    //单位性质
    private String industry;
    //单位地址
    private String address;
    //单位电话
    private String phone;

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
