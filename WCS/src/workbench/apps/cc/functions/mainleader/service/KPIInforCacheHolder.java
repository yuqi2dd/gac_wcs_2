package workbench.apps.cc.functions.mainleader.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/***
 * KPIInforCacheHolder
 * Liu,Eric 2010-11-17
 * For KPIInforCacheHolder
 * TEMP:0.1
 */


public class KPIInforCacheHolder {
	
	private String positionId;
	
	private long createTimestamp;

	private Map<String,KpiHelperForPosition> positionKpiHelperMap = new HashMap<String, KpiHelperForPosition>();
	
	private Map<String,List<KpiHelperForUser>> positionUserListMap = new HashMap<String, List<KpiHelperForUser>>();

	private long expireTimestamp;
	

	public String getPositionId() {
		return positionId;
	}


	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}


	public long getCreateTimestamp() {
		return createTimestamp;
	}


	public void setCreateTimestamp(long createTimestamp) {
		this.createTimestamp = createTimestamp;
	}


	public Map<String, KpiHelperForPosition> getPositionKpiHelperMap() {
		return positionKpiHelperMap;
	}


	public void setPositionKpiHelperMap(
			Map<String, KpiHelperForPosition> positionKpiHelperMap) {
		this.positionKpiHelperMap = positionKpiHelperMap;
	}


	public Map<String, List<KpiHelperForUser>> getPositionUserListMap() {
		return positionUserListMap;
	}


	public void setPositionUserListMap(
			Map<String, List<KpiHelperForUser>> positionUserListMap) {
		this.positionUserListMap = positionUserListMap;
	}


	public long getExpireTimestamp() {
		return expireTimestamp;
	}


	public void setExpireTimestamp(long expireTimestamp) {
		this.expireTimestamp = expireTimestamp;
	}


	public void addToPositionKpiHelper(String positionId,KpiHelperForPosition kpiHelperForPosition){
		positionKpiHelperMap.put(positionId, kpiHelperForPosition);
	}
	
	public void addToPositionUserList(String positionId,List<KpiHelperForUser> KpiHelperForUserList){
		positionUserListMap.put(positionId, KpiHelperForUserList);
	}

	
}
