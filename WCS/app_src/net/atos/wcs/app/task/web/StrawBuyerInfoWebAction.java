package net.atos.wcs.app.task.web;


import java.util.HashMap;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.strawbuyer.StrawBuyer;
import net.sf.json.JSONObject;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;

public class StrawBuyerInfoWebAction extends AppWebAction{
	
	/**
	 * 准备更新代购信息
	 */
	public Object actPreUpdate(){
		Map<String, Object> result = new HashMap<String, Object>();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		try{
			//获取straw buyer info
			SQL sqlStraw = SQL.begin().sql("select o from StrawBuyer o where o.caseId = ? ",caseId).end();
			StrawBuyer sb = (StrawBuyer)HibernateTemplateEx.getInstance().findOneByHql(sqlStraw);
			result.put("state", "001");
			result.put("strawInfo", sb);
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "获取代购信息异常："+e.getMessage());
    		logger.error("获取代购信息异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 更新代购信息
	 */
	public Object actUpdate(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String strawbuyerId = request("strawbuyerId").stringValue();		
			final	String caseId = request("caseId").stringValue();
			final	String hasStrawbuyer = request("hasStrawbuyer").stringValue();
				String strawbuyerName = request("strawbuyerName").stringValue();
				String strawbuyerIdNumber = request("strawbuyerIdNumber").stringValue();
				String strawbuyerContactPhone = request("strawbuyerContactPhone").stringValue();
				String strawbuyerResidentialAddress = request("strawbuyerResidentialAddress").stringValue();
				String strawbuyerWorkAddress = request("strawbuyerWorkAddress").stringValue();
				String strawbuyerUnitAddress = request("strawbuyerUnitAddress").stringValue();
				
				
			final	StrawBuyer	straw = (StrawBuyer)HibernateTemplateEx.getInstance().get(StrawBuyer.class, strawbuyerId);
				if(straw==null){
				final	StrawBuyer	sb = new StrawBuyer();
					sb.setHasStrawbuyer(hasStrawbuyer);
					sb.setStrawbuyerName(strawbuyerName);
					sb.setCaseId(caseId);
					sb.setStrawbuyerIdNumber(strawbuyerIdNumber);
					sb.setStrawbuyerContactPhone(strawbuyerContactPhone);
					sb.setStrawbuyerResidentialAddress(strawbuyerResidentialAddress);
					sb.setStrawbuyerWorkAddress(strawbuyerWorkAddress);
					sb.setStrawbuyerUnitAddress(strawbuyerUnitAddress);
					
					HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						
						public Object doInHibernate(Session session) throws HibernateException {
							
							HibernateTemplateEx.getInstance().save(sb);
							HibernateTemplateEx.getInstance().flush();
							
							CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
							caseSum.setStrawbuyerFlag(hasStrawbuyer);
							HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
							return null;
						}
					});
				}
				else
				{
					straw.setHasStrawbuyer(hasStrawbuyer);
					straw.setStrawbuyerName(strawbuyerName);
					straw.setCaseId(caseId);
					straw.setStrawbuyerIdNumber(strawbuyerIdNumber);
					straw.setStrawbuyerContactPhone(strawbuyerContactPhone);
					straw.setStrawbuyerResidentialAddress(strawbuyerResidentialAddress);
					straw.setStrawbuyerWorkAddress(strawbuyerWorkAddress);
					straw.setStrawbuyerUnitAddress(strawbuyerUnitAddress);
		            HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						
						public Object doInHibernate(Session session) throws HibernateException {
							
							HibernateTemplateEx.getInstance().saveOrUpdate(straw);
							HibernateTemplateEx.getInstance().flush();
							
							CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
							caseSum.setStrawbuyerFlag(hasStrawbuyer);
							HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
							return null;
						}
					});
				}
				result.put("state", "001");
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "更新代购信息异常："+e.getMessage());
    		logger.error("更新代购信息异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
