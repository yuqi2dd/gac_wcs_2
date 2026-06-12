package workbench.apps.cc.functions.infmodule.RegionInfo;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.app.cc.entities.generated.RegionInfo;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;

public class RegionInfoHibernateSaver {
	
	/**
	 * 批量提交所有地区映射数据
	 * @param regionInfoList
	 * @throws Exception
	 */
	public void saveData(final List<RegionInfo> regionInfoList) throws Exception {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				for (RegionInfo regionInfo : regionInfoList) {
					HibernateTemplateEx.getInstance().save(regionInfo);
				}
				return null;
			}});
	}
	
	/**
	 *删除数据库已有地区映射数据
	 */
	public void deleteAllData() {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				SQL sql = SQL.begin().sql("delete RegionInfo").end();
				HibernateTemplateEx.getInstance().executeUpdate(sql);
			return null;
		}});
	}
	
	public String queryCityBranchCode(String code) {
		if (code == null) {
			return null;
		}
		RegionInfo regionInfo = (RegionInfo)EntityManager.getInstance().get(RegionInfo.class.getName(), code);
		if (regionInfo == null) {
			return null;
		}
		return regionInfo.getCityBranchCode();
	}
	
	public Map<String,String> allRegionInfo() {
		Map<String,String> regionMap = new HashMap<String,String>();
		SQL sql = SQL.begin().sql("select regionInfo.code, regionInfo.cityBranchCode from RegionInfo regionInfo").end();
		List regionInfoList = HibernateTemplateEx.getInstance().findByHQL(sql); 
		if (regionInfoList == null || regionInfoList.size() <= 0) {
			return null;
		}
		Iterator items = regionInfoList.iterator(); 
		while (items.hasNext()) {
			Object[] object = (Object[])items.next();
			if (object[0] == null || object[1] == null) {
				continue;
			}
			regionMap.put(String.valueOf(object[0]).trim(), String.valueOf(object[1]).trim());
		}
		return regionMap;
	}
}
