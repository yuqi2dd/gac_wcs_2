package net.atos.wcs.app.common.utils;

import java.util.List;

import workbench.core.model.view.Pager;

@SuppressWarnings("rawtypes")
public class JsonPager {

	private int pageSize;
    private int currentPage;
    private int totalCount;
    private int currentPos;
    private boolean readOnly=false;
 
	private List pageData;
	public int getPageSize() {
		return pageSize;
	}
	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}
	public int getCurrentPage() {
		return currentPage;
	}
	public void setCurrentPage(int currentPage) {
		this.currentPage = currentPage;
	}
	public int getTotalCount() {
		return totalCount;
	}
	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}
	public int getCurrentPos() {
		return currentPos;
	}
	public void setCurrentPos(int currentPos) {
		this.currentPos = currentPos;
	}
	public boolean isReadOnly() {
		return readOnly;
	}
	public void setReadOnly(boolean readOnly) {
		this.readOnly = readOnly;
	}
	public List getPageData() {
		return pageData;
	}
	public void setPageData(List pageData) {
		this.pageData = pageData;
	}
    
    public void initData(Pager pager){
    	this.currentPage=pager.getCurrentPage();
    	this.currentPos=pager.getCurrentPos();
    	this.pageData=pager.getPageData();
    	this.pageSize=pager.getPageSize();
    	this.totalCount = pager.getTotalCount();
    }
}
