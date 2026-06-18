package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TM_CHANNEL_FILTER")
public class ChannelFilter {

    @Id
    @Column(name = "FILTER_ID", length = 4)
    private String filterId;

    @Column(name = "CUSTOM_FILTER", length = 1)
    private String customFilter;

    @Column(name = "GOLD_CARD", length = 1)
    private String goldCard;

    @Column(name = "PLATINUM", length = 1)
    private String platinum;

    @Column(name = "VIP", length = 1)
    private String vip;

    @Column(name = "FILTER_TYPE", nullable = false, length = 1)
    private String filterType;

    public String getFilterId() {
        return filterId;
    }

    public void setFilterId(String filterId) {
        this.filterId = filterId;
    }

    public String getCustomFilter() {
        return customFilter;
    }

    public void setCustomFilter(String customFilter) {
        this.customFilter = customFilter;
    }

    public String getGoldCard() {
        return goldCard;
    }

    public void setGoldCard(String goldCard) {
        this.goldCard = goldCard;
    }

    public String getPlatinum() {
        return platinum;
    }

    public void setPlatinum(String platinum) {
        this.platinum = platinum;
    }

    public String getVip() {
        return vip;
    }

    public void setVip(String vip) {
        this.vip = vip;
    }

    public String getFilterType() {
        return filterType;
    }

    public void setFilterType(String filterType) {
        this.filterType = filterType;
    }
}
