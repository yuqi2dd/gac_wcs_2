package net.atos.wcs.entity.pbc;

/**
 * 居住信息
 */
public class AddressInfo {
    //居住地址
    private String address;
    //住宅电话
    private String phone;
    //居住状况
    private String situation;
    //信息更新日期
    private String updateDate;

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

    public String getSituation() {
        return situation;
    }

    public void setSituation(String situation) {
        this.situation = situation;
    }

    public String getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(String updateDate) {
        this.updateDate = updateDate;
    }
}
