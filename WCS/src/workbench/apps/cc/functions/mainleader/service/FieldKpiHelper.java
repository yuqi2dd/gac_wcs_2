package workbench.apps.cc.functions.mainleader.service;

public class FieldKpiHelper {
	
	private String regionCode;
	private String regionName;
	private String userId;
	private Integer stockCount = 0;
	private Integer newCount = 0;
	private Integer brandNewCount = 0;
	private Integer ptpCount = 0;
	private Integer ptpBrokenCount = 0;
	private Integer fvCount = 0;
	private Integer fcCount = 0;
	private Integer fsCount = 0;
	private Integer tcAtTotal = 0;
	private Integer tcAtHandling = 0;
	private Integer lcAtTotal = 0;
	private Integer lcAtHandling = 0;
	private Integer moreThan10DaysNoFVCount = 0;
	private Integer moreThan3DaysNoFCCount = 0;
	
	public String getRegionCode() {
		return regionCode;
	}
	public void setRegionCode(String regionCode) {
		this.regionCode = regionCode;
	}
	public Integer getStockCount() {
		return stockCount;
	}
	public void setStockCount(Integer stockCount) {
		this.stockCount = stockCount;
	}
	public Integer getNewCount() {
		return newCount;
	}
	public void setNewCount(Integer newCount) {
		this.newCount = newCount;
	}
	public Integer getBrandNewCount() {
		return brandNewCount;
	}
	public void setBrandNewCount(Integer brandNewCount) {
		this.brandNewCount = brandNewCount;
	}
	public Integer getPtpCount() {
		return ptpCount;
	}
	public void setPtpCount(Integer ptpCount) {
		this.ptpCount = ptpCount;
	}
	public Integer getPtpBrokenCount() {
		return ptpBrokenCount;
	}
	public void setPtpBrokenCount(Integer ptpBrokenCount) {
		this.ptpBrokenCount = ptpBrokenCount;
	}
	public Integer getFvCount() {
		return fvCount;
	}
	public void setFvCount(Integer fvCount) {
		this.fvCount = fvCount;
	}
	public Integer getFcCount() {
		return fcCount;
	}
	public void setFcCount(Integer fcCount) {
		this.fcCount = fcCount;
	}
	public Integer getTcAtTotal() {
		return tcAtTotal;
	}
	public void setTcAtTotal(Integer tcAtTotal) {
		this.tcAtTotal = tcAtTotal;
	}
	public Integer getTcAtHandling() {
		return tcAtHandling;
	}
	public void setTcAtHandling(Integer tcAtHandling) {
		this.tcAtHandling = tcAtHandling;
	}
	public Integer getLcAtTotal() {
		return lcAtTotal;
	}
	public void setLcAtTotal(Integer lcAtTotal) {
		this.lcAtTotal = lcAtTotal;
	}
	public Integer getLcAtHandling() {
		return lcAtHandling;
	}
	public void setLcAtHandling(Integer lcAtHandling) {
		this.lcAtHandling = lcAtHandling;
	}
	public Integer getMoreThan10DaysNoFVCount() {
		return moreThan10DaysNoFVCount;
	}
	public void setMoreThan10DaysNoFVCount(Integer moreThan10DaysNoFVCount) {
		this.moreThan10DaysNoFVCount = moreThan10DaysNoFVCount;
	}
	public Integer getMoreThan3DaysNoFCCount() {
		return moreThan3DaysNoFCCount;
	}
	public void setMoreThan3DaysNoFCCount(Integer moreThan3DaysNoFCCount) {
		this.moreThan3DaysNoFCCount = moreThan3DaysNoFCCount;
	}
	public String getRegionName() {
		return regionName;
	}
	public void setRegionName(String regionName) {
		this.regionName = regionName;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userid) {
		this.userId = userid;
	}
	public Integer getFsCount() {
		return fsCount;
	}
	public void setFsCount(Integer fsCount) {
		this.fsCount = fsCount;
	}
	
	
}
