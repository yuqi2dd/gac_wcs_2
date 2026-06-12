package com.worldline.wcs.web.bizparameters.tabpagelink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_TAB_PAGE")
public class TabPage {

    @Id
    @Column(name = "TAB_PAGE_CODE")
    private String tabPageCode;

    @Column(name = "TAB_PAGE_NAME")
    private String tabPageName;

    @Column(name = "TAB_PAGE_NAME_EN")
    private String tabPageNameEn;

    @Column(name = "TAB_PAGE_SCRIPT")
    private String tabPageScript;

    @Column(name = "TAB_PAGE_URL")
    private String tabPageUrl;

    public String getTabPageCode() { return tabPageCode; }
    public void setTabPageCode(String tabPageCode) { this.tabPageCode = tabPageCode; }
    public String getTabPageName() { return tabPageName; }
    public void setTabPageName(String tabPageName) { this.tabPageName = tabPageName; }
    public String getTabPageNameEn() { return tabPageNameEn; }
    public void setTabPageNameEn(String tabPageNameEn) { this.tabPageNameEn = tabPageNameEn; }
    public String getTabPageScript() { return tabPageScript; }
    public void setTabPageScript(String tabPageScript) { this.tabPageScript = tabPageScript; }
    public String getTabPageUrl() { return tabPageUrl; }
    public void setTabPageUrl(String tabPageUrl) { this.tabPageUrl = tabPageUrl; }
}
