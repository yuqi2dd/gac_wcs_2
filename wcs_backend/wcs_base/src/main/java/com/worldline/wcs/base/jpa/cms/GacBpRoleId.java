package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Objects;

public class GacBpRoleId implements Serializable {

    private Long businessPartnerId;
    private String roleCde;

    public GacBpRoleId() {
    }
    public Long getBusinessPartnerId() {        return businessPartnerId;    }    public void setBusinessPartnerId(Long businessPartnerId) {        this.businessPartnerId = businessPartnerId;    }    public String getRoleCde() {        return roleCde;    }    public void setRoleCde(String roleCde) {        this.roleCde = roleCde;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpRoleId that)) {
            return false;
        }
        return Objects.equals(businessPartnerId, that.businessPartnerId) && Objects.equals(roleCde, that.roleCde);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessPartnerId, roleCde);
    }
}
