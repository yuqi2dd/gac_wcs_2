package net.atos.wcs.entity.tabPage;

import java.util.HashSet;
import java.util.Set;

/**
 * CtCaseOperate entity. @author MyEclipse Persistence Tools
 */

public class TabPage implements java.io.Serializable {

	// Fields

	private String tabPageCode;
	private String tabPageName;
	private String tabPageNameEn;
	private String tabPageScript;
	private String tabPageUrl;
	private int tabPageOrder;
	private String displayFlag; // œ‘ æ±Í ∂
	public String getTabPageCode() {
		return tabPageCode;
	}
	public void setTabPageCode(String tabPageCode) {
		this.tabPageCode = tabPageCode;
	}
	public String getTabPageName() {
		return tabPageName;
	}
	public void setTabPageName(String tabPageName) {
		this.tabPageName = tabPageName;
	}
	public String getTabPageNameEn() {
		return tabPageNameEn;
	}
	public void setTabPageNameEn(String tabPageNameEn) {
		this.tabPageNameEn = tabPageNameEn;
	}
	public String getTabPageScript() {
		return tabPageScript;
	}
	public void setTabPageScript(String tabPageScript) {
		this.tabPageScript = tabPageScript;
	}
	public String getTabPageUrl() {
		return tabPageUrl;
	}
	public void setTabPageUrl(String tabPageUrl) {
		this.tabPageUrl = tabPageUrl;
	}
	public int getTabPageOrder() {
		return tabPageOrder;
	}
	public void setTabPageOrder(int tabPageOrder) {
		this.tabPageOrder = tabPageOrder;
	}

	public String getDisplayFlag() {
		return displayFlag;
	}

	public void setDisplayFlag(String displayFlag) {
		this.displayFlag = displayFlag;
	}
}