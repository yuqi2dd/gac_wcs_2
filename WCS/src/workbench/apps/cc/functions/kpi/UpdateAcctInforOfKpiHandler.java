package workbench.apps.cc.functions.kpi;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.app.cc.entities.generated.EfficiencyTotal;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class UpdateAcctInforOfKpiHandler {
	private String caseTypeId = "0001";
	protected Log logger = LogFactory.getLog(getClass());
//	private Map<String, Position> positionMap = new HashMap<String, Position>();
	private Map<String, String> caseIdAndUserPositionId = new HashMap<String, String>();
	private Map<String, EfficiencyTotal> rePaymentHelper = new HashMap<String, EfficiencyTotal>();
	public List selectRePaymentCase() {

		//Modify for TMF
//		SQL sql = SQLMapService.getSQLClassByName("getTxntxnamtInfo", new ArrayList());
		SQL sql = SQLMapService.getSQLClassByName("getTxntxnamtInfo4TMF", new ArrayList());
		
		List list = JdbcTemplateEx.getInstance().find(sql);
		return list;
	}
	public void startUpdate(List rePatmentCase){
		for(Iterator it = rePatmentCase.iterator();it.hasNext();){
			Map inforMap = (Map)it.next();
			String caseId = (String)inforMap.get("case_Id");
			String userId = (String)inforMap.get("userId");
			String positionId = (String)inforMap.get("positionId");
			BigDecimal txntxnamt = (BigDecimal)inforMap.get("txntxnamt");
			if(positionId!=null&&!"".equals(positionId)){
//				List list = getEfficiency(positionId);
//				if(list==null){
//					Position position = null;
//					if(positionMap.containsKey(positionId)){
//						position =(Position) positionMap.get(positionId);
//					}
//					else{
//						position = getPositionById(positionId);
//						positionMap.put(positionId, position);
//					}
					newEfficiencyTotal(caseId,userId,positionId,txntxnamt);
				}
//			}
			else{
				logger.error("positionId is null");
				continue;
			}
			
		}
		if(rePaymentHelper!=null&&rePaymentHelper.size()>0){
			saveEfficiencyTotal();
		}
		clear();
	}
	
	private void clear() {
//		if(positionMap!=null&&positionMap.size()>0){
//			positionMap.clear();
//		}
		if(rePaymentHelper!=null&&rePaymentHelper.size()>0){
			rePaymentHelper.clear();
		}
	}
	private void saveEfficiencyTotal() {
		List<EfficiencyTotal> saveList = new ArrayList<EfficiencyTotal>(rePaymentHelper.size());
		for(Iterator<EfficiencyTotal> it = rePaymentHelper.values().iterator();it.hasNext();){
			EfficiencyTotal efficiencyTotal= (EfficiencyTotal)it.next();
			saveList.add(efficiencyTotal);
			if(saveList.size()>1000){
				try{
					batchSave(saveList);
					saveList.clear();
				}
				catch(Exception e){
					logger.error("Exception:Batch save EfficiencyTotal!Start signSave now");
					signSave(saveList);
					saveList.clear();
				}
			}
		}
		if(saveList.size()>0){
			try{
				batchSave(saveList);
				saveList.clear();
			}
			catch(Exception e){
				logger.error("Exception:Batch save EfficiencyTotal!Start signSave now");
				signSave(saveList);
				saveList.clear();
			}
		}
	}
	private void batchSave(final List saveList) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().saveOrUpdateAll(saveList);
				HibernateTemplateEx.getInstance().flush();
				return null;
			}
	 });
	}
	private void signSave(final List saveList){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator it = saveList.iterator();it.hasNext();){
					EfficiencyTotal efficiencyTotal = (EfficiencyTotal) it.next();
					try{
						HibernateTemplateEx.getInstance().saveOrUpdate(efficiencyTotal);
					}
					catch(Exception e){
						logger.error("There is a error when saving EfficiencyTotal");
					}
				}
				return null;
			}
		});
		HibernateTemplateEx.getInstance().flush();
		
	}
	
	
	private void newEfficiencyTotal(String caseId,String userId,String positionId,BigDecimal txntxnamt){
		String key = null;
		if(userId==null||"".equals(userId))
			key = positionId.trim()+"_NULL";
		else
			key = positionId.trim()+"_"+userId.trim();
		boolean caseRePayMentWasSave = false;
		if(caseIdAndUserPositionId.containsKey(caseId)&&key.equals(caseIdAndUserPositionId.get(caseId))){
			//caseId-key组合存在caseIdAndUserPositionId的map中
			caseRePayMentWasSave = true;
		}else{//caseId-key不存在caseIdAndUserPositionId的map中
			 if(txntxnamt.compareTo(new BigDecimal(1))==1) {
			   caseRePayMentWasSave = false;
			   caseIdAndUserPositionId.put(caseId, key);
			 }
		}
		//positonId_userId为主键，保存efficiencyTotal的map 
		if(rePaymentHelper.containsKey(key)){ //已存在key，不新建efficiencyTotal，直接更新值
			EfficiencyTotal efficiencyTotal = rePaymentHelper.get(key);
		//updated by mz 20101125
		    if(txntxnamt.compareTo(new BigDecimal(1))==1) {
			  if(!caseRePayMentWasSave)  //为false时，payCount++，否则只有payAcctCount++
				efficiencyTotal.addPayCount();			
			  efficiencyTotal.addPayAcctCount();
		    }
			efficiencyTotal.addPayAmount(txntxnamt);
			efficiencyTotal.addPayAcctAmount(txntxnamt);
			return;
		}
		//不存在key，新建efficiencyTotal，并更新值
		EfficiencyTotal efficiencyTotal = new EfficiencyTotal();
		efficiencyTotal.setStatDate(DateUtils.getBusinessDate(caseTypeId));
		efficiencyTotal.setPeriodSign(DateUtils.getBusinessDate("yyyyMM", caseTypeId));
		efficiencyTotal.setUserId(userId);
		efficiencyTotal.setPositionId(positionId);
		efficiencyTotal.setPayAmount(txntxnamt);
		//updated by mz 20101125
		if(txntxnamt.compareTo(new BigDecimal(1))==1) {
			efficiencyTotal.addPayCount();
			efficiencyTotal.addPayAcctCount();
		}		
		efficiencyTotal.setPayAcctAmount(txntxnamt);		
		rePaymentHelper.put(key, efficiencyTotal);
		return;
	}
}
